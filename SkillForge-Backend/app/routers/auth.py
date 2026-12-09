from fastapi import APIRouter, BackgroundTasks, HTTPException, status

from app.core.config import get_settings

from app.core.dependencies import CurrentUser, DbSession
from app.schemas.auth import (
    AuthResponse, ForgotPasswordRequest, LoginRequest, MessageResponse, RegisterRequest, ResetPasswordRequest,
)
from app.schemas.user import UserOut
from app.services import auth_service

router = APIRouter(prefix="/auth", tags=["Authentication"])


@router.post("/register", response_model=AuthResponse, status_code=status.HTTP_201_CREATED)
def register(data: RegisterRequest, db: DbSession):
    user = auth_service.register_user(db, data)
    return auth_service.build_auth_response(user)


@router.post("/login", response_model=AuthResponse)
def login(data: LoginRequest, db: DbSession):
    user = auth_service.authenticate(db, data.identifier, data.password)
    return auth_service.build_auth_response(user)


@router.get("/me", response_model=UserOut)
def me(user: CurrentUser):
    return user


@router.post("/forgot-password", response_model=MessageResponse)
def forgot_password(data: ForgotPasswordRequest, db: DbSession, background: BackgroundTasks):
    settings = get_settings()
    if not settings.smtp_configured and settings.is_production:
        # Be honest: we cannot deliver email, so do not claim that we did.
        raise HTTPException(status.HTTP_503_SERVICE_UNAVAILABLE,
                            "Password reset by email is not available: no email service is configured on this server")
    # Same response whether or not the email exists (prevents account enumeration).
    found = auth_service.create_reset_for_email(db, data.email)
    if found:
        background.add_task(auth_service.send_reset_email, *found)
    if settings.smtp_configured:
        return MessageResponse(message="If an account with that email exists, a reset email has been sent.")
    return MessageResponse(message="DEVELOPMENT MODE: no email service configured. If the account exists, "
                                   "the reset token was written to the server console log (not emailed).")


@router.post("/reset-password", response_model=MessageResponse)
def reset_password(data: ResetPasswordRequest, db: DbSession):
    auth_service.reset_password(db, data.token, data.new_password)
    return MessageResponse(message="Password updated. You can now log in with your new password.")
