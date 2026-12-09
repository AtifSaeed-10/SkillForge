"""Reusable FastAPI dependencies: DB session + authentication."""
from typing import Annotated

from fastapi import Depends, HTTPException, status
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from sqlalchemy.orm import Session

from app.core.security import decode_access_token
from app.db.database import get_db
from app.models import User

DbSession = Annotated[Session, Depends(get_db)]

# auto_error=False so we control the status code/message ourselves.
_bearer = HTTPBearer(auto_error=False, description="Paste the access_token from /auth/login")


def _unauthorized(detail: str) -> HTTPException:
    return HTTPException(status.HTTP_401_UNAUTHORIZED, detail, headers={"WWW-Authenticate": "Bearer"})


def _user_from_credentials(creds: HTTPAuthorizationCredentials, db: Session) -> User:
    user_id = decode_access_token(creds.credentials)
    if user_id is None:
        raise _unauthorized("Invalid or expired token")
    user = db.get(User, user_id)
    if user is None:
        raise _unauthorized("User no longer exists")
    if not user.is_active:
        raise HTTPException(status.HTTP_403_FORBIDDEN, "Account is deactivated")
    return user


def get_current_user(
    db: DbSession,
    creds: Annotated[HTTPAuthorizationCredentials | None, Depends(_bearer)],
) -> User:
    if creds is None:
        raise _unauthorized("Not authenticated")
    return _user_from_credentials(creds, db)


def get_optional_user(
    db: DbSession,
    creds: Annotated[HTTPAuthorizationCredentials | None, Depends(_bearer)],
) -> User | None:
    """For public endpoints that add per-user info when a token is supplied.
    No token -> None. A token that is present but invalid -> 401 (never silently ignored)."""
    if creds is None:
        return None
    return _user_from_credentials(creds, db)


CurrentUser = Annotated[User, Depends(get_current_user)]
OptionalUser = Annotated[User | None, Depends(get_optional_user)]
