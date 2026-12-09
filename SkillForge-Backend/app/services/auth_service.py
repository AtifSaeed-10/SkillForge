import logging
import smtplib
from email.message import EmailMessage

from fastapi import HTTPException, status
from sqlalchemy import func, or_, select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from app.core.config import get_settings
from app.core.security import (
    create_access_token, create_reset_token, decode_reset_token, hash_password,
    password_needs_rehash, reset_fingerprint_matches, verify_password,
)
from app.models import User
from app.schemas.auth import AuthResponse, RegisterRequest

log = logging.getLogger("skillforge.auth")


def build_auth_response(user: User) -> AuthResponse:
    return AuthResponse(
        access_token=create_access_token(user.user_id),
        user_id=user.user_id, full_name=user.full_name, username=user.username, email=user.email,
    )


def register_user(db: Session, data: RegisterRequest) -> User:
    email = data.email.lower()
    # Case-insensitive duplicate checks, with separate messages so the app can show them.
    if db.scalar(select(User.user_id).where(func.lower(User.email) == email)):
        raise HTTPException(status.HTTP_409_CONFLICT, "An account with this email already exists")
    if db.scalar(select(User.user_id).where(func.lower(User.username) == data.username.lower())):
        raise HTTPException(status.HTTP_409_CONFLICT, "This username is already taken")

    user = User(full_name=data.full_name, username=data.username, email=email,
                password_hash=hash_password(data.password))
    db.add(user)
    try:
        db.commit()
    except IntegrityError:  # two requests raced past the checks above
        db.rollback()
        raise HTTPException(status.HTTP_409_CONFLICT, "Email or username already in use")
    db.refresh(user)
    return user


def authenticate(db: Session, identifier: str, password: str) -> User:
    ident = identifier.strip().lower()
    user = db.scalar(select(User).where(or_(func.lower(User.email) == ident, func.lower(User.username) == ident)))
    # verify_password runs a dummy hash check when user is None (constant-ish timing).
    ok = verify_password(password, user.password_hash if user else None)
    if not user or not ok:
        raise HTTPException(status.HTTP_401_UNAUTHORIZED, "Invalid email/username or password",
                            headers={"WWW-Authenticate": "Bearer"})
    if not user.is_active:
        raise HTTPException(status.HTTP_403_FORBIDDEN, "Account is deactivated")
    if password_needs_rehash(user.password_hash):  # upgrade old hashes transparently
        user.password_hash = hash_password(password)
        db.commit()
    return user


# ------------------------------------------------------------ password reset
def send_reset_email(to_email: str, token: str) -> None:
    """Deliver the reset token.

    * SMTP configured  -> a real email is sent.
    * No SMTP, dev     -> the token is printed to the SERVER LOG ONLY (never in the API response).
    * No SMTP, prod    -> nothing is sent; a warning is logged. We never pretend delivery happened.
    """
    s = get_settings()
    if s.smtp_configured:
        msg = EmailMessage()
        msg["Subject"] = "SkillForge password reset"
        msg["From"] = s.smtp_from
        msg["To"] = to_email
        link = s.password_reset_url_template.format(token=token)
        msg.set_content(
            f"Someone asked to reset your SkillForge password.\n\n"
            f"Open this link (valid for {s.password_reset_expire_minutes} minutes):\n{link}\n\n"
            f"Reset token: {token}\n\nIf this wasn't you, ignore this email."
        )
        try:
            with smtplib.SMTP(s.smtp_host, s.smtp_port, timeout=15) as smtp:
                if s.smtp_use_tls:
                    smtp.starttls()
                if s.smtp_username:
                    smtp.login(s.smtp_username, s.smtp_password or "")
                smtp.send_message(msg)
            log.info("Password reset email sent to user")
        except Exception:
            log.exception("Failed to send password reset email")
    elif not s.is_production:
        log.warning("DEV ONLY - email not configured. Reset token for %s: %s", to_email, token)
    else:
        log.warning("Password reset requested but no email service is configured; nothing was sent.")


def create_reset_for_email(db: Session, email: str) -> tuple[str, str] | None:
    """Returns (email, token) if the account exists and is active, else None."""
    user = db.scalar(select(User).where(func.lower(User.email) == email.lower()))
    if not user or not user.is_active:
        return None
    return user.email, create_reset_token(user.user_id, user.password_hash)


def reset_password(db: Session, token: str, new_password: str) -> None:
    bad = HTTPException(status.HTTP_400_BAD_REQUEST, "Invalid or expired reset token")
    decoded = decode_reset_token(token)
    if not decoded:
        raise bad
    user_id, fp = decoded
    user = db.get(User, user_id)
    if not user or not user.is_active or not reset_fingerprint_matches(fp, user.password_hash):
        raise bad  # also covers "token already used"
    user.password_hash = hash_password(new_password)
    db.commit()
