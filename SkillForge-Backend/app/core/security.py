"""Password hashing (Argon2) and JWT helpers."""
import hashlib
from datetime import datetime, timedelta, timezone

import jwt
from argon2 import PasswordHasher
from argon2.exceptions import InvalidHashError, VerificationError

from app.core.config import get_settings

_hasher = PasswordHasher()  # Argon2id with the library's recommended parameters

# Used so a login attempt for an unknown user costs the same time as a real one
# (prevents revealing which accounts exist by measuring response time).
_DUMMY_HASH = _hasher.hash("not-a-real-password")


def hash_password(plain: str) -> str:
    return _hasher.hash(plain)


def verify_password(plain: str, hashed: str | None) -> bool:
    try:
        return _hasher.verify(hashed or _DUMMY_HASH, plain) and hashed is not None
    except (VerificationError, InvalidHashError):
        return False


def password_needs_rehash(hashed: str) -> bool:
    return _hasher.check_needs_rehash(hashed)


# ---------------------------------------------------------------- JWT -------
def _encode(payload: dict, expires: timedelta) -> str:
    s = get_settings()
    now = datetime.now(timezone.utc)
    payload = {**payload, "iat": now, "exp": now + expires}
    return jwt.encode(payload, s.jwt_secret_key, algorithm=s.jwt_algorithm)


def _decode(token: str, expected_type: str) -> dict | None:
    s = get_settings()
    try:
        data = jwt.decode(token, s.jwt_secret_key, algorithms=[s.jwt_algorithm],
                          options={"require": ["exp", "sub"]})
    except jwt.PyJWTError:
        return None
    if data.get("type") != expected_type:
        return None  # e.g. a reset token must never work as an access token
    return data


def create_access_token(user_id: int) -> str:
    s = get_settings()
    return _encode({"sub": str(user_id), "type": "access"},
                   timedelta(minutes=s.access_token_expire_minutes))


def decode_access_token(token: str) -> int | None:
    data = _decode(token, "access")
    if not data:
        return None
    try:
        return int(data["sub"])
    except (TypeError, ValueError):
        return None


def _fingerprint(password_hash: str) -> str:
    return hashlib.sha256(password_hash.encode()).hexdigest()[:24]


def create_reset_token(user_id: int, current_password_hash: str) -> str:
    """Stateless, single-use reset token.

    It embeds a fingerprint of the user's *current* password hash. As soon as the
    password changes, the fingerprint no longer matches, so the token dies. This
    gives us single-use tokens without adding a table to the existing database.
    """
    s = get_settings()
    return _encode({"sub": str(user_id), "type": "pwd_reset", "fp": _fingerprint(current_password_hash)},
                   timedelta(minutes=s.password_reset_expire_minutes))


def decode_reset_token(token: str) -> tuple[int, str] | None:
    data = _decode(token, "pwd_reset")
    if not data or "fp" not in data:
        return None
    try:
        return int(data["sub"]), data["fp"]
    except (TypeError, ValueError):
        return None


def reset_fingerprint_matches(fp: str, current_password_hash: str) -> bool:
    import hmac
    return hmac.compare_digest(fp, _fingerprint(current_password_hash))
