import logging
import jwt
from sqlalchemy import text

from app.core.config import get_settings
from app.core.security import create_access_token, create_reset_token
from tests.conftest import auth_header, register


def test_database_connectivity(client):
    r = client.get("/health")
    assert r.status_code == 200 and r.json()["database"] == "connected"


def test_register_success_and_password_is_argon2(client, db_engine):
    data = register(client)
    assert data["token_type"] == "bearer" and data["access_token"]
    assert {"user_id", "full_name", "username", "email"} <= data.keys()
    assert "password" not in str(data).lower()
    with db_engine.connect() as c:
        stored = c.execute(text("SELECT password_hash FROM users WHERE email='alice@example.com'")).scalar()
    assert stored.startswith("$argon2id$") and "Password1" not in stored


def test_register_duplicates_are_rejected_case_insensitively(client):
    register(client)
    r = client.post("/auth/register", json={"full_name": "X", "username": "other", "email": "ALICE@example.com", "password": "Password1"})
    assert r.status_code == 409 and "email" in r.json()["detail"]
    r = client.post("/auth/register", json={"full_name": "X", "username": "ALICE", "email": "new@example.com", "password": "Password1"})
    assert r.status_code == 409 and "username" in r.json()["detail"]


def test_register_validation(client):
    base = {"full_name": "A", "username": "valid_name", "email": "a@example.com", "password": "Password1"}
    for bad in ({"email": "not-an-email"}, {"password": "short1"}, {"password": "nodigitshere"},
                {"username": "a b"}, {"username": "ab"}):
        assert client.post("/auth/register", json={**base, **bad}).status_code == 422


def test_login_with_email_and_username(client):
    register(client)
    for ident in ("alice@example.com", "ALICE@example.com", "alice"):
        r = client.post("/auth/login", json={"identifier": ident, "password": "Password1"})
        assert r.status_code == 200, ident
        assert r.json()["username"] == "alice"


def test_login_invalid_credentials(client):
    register(client)
    for body in ({"identifier": "alice", "password": "WrongPass1"}, {"identifier": "ghost", "password": "Password1"}):
        r = client.post("/auth/login", json=body)
        assert r.status_code == 401
        assert r.json()["detail"] == "Invalid email/username or password"  # same message either way


def test_jwt_protects_routes(client, alice):
    assert client.get("/auth/me").status_code == 401
    assert client.get("/auth/me", headers=auth_header("garbage")).status_code == 401
    r = client.get("/auth/me", headers=alice["headers"])
    assert r.status_code == 200 and r.json()["email"] == "alice@example.com"
    assert "password_hash" not in r.json()


def test_expired_and_wrong_type_tokens_rejected(client, alice):
    s = get_settings()
    expired = jwt.encode({"sub": "1", "type": "access", "exp": 1}, s.jwt_secret_key, algorithm=s.jwt_algorithm)
    assert client.get("/auth/me", headers=auth_header(expired)).status_code == 401
    forged = jwt.encode({"sub": "1", "type": "access", "exp": 9999999999}, "x" * 40, algorithm="HS256")
    assert client.get("/auth/me", headers=auth_header(forged)).status_code == 401
    reset = create_reset_token(1, "somehash")  # a reset token must not work as an access token
    assert client.get("/auth/me", headers=auth_header(reset)).status_code == 401


def test_deactivated_user_cannot_use_token_or_login(client, alice, db_engine):
    with db_engine.begin() as c:
        c.execute(text("UPDATE users SET is_active=false"))
    assert client.get("/auth/me", headers=alice["headers"]).status_code == 403
    assert client.post("/auth/login", json={"identifier": "alice", "password": "Password1"}).status_code == 403


def test_password_reset_flow_is_single_use(client, alice, caplog):
    caplog.set_level(logging.WARNING, logger="skillforge.auth")
    r = client.post("/auth/forgot-password", json={"email": "alice@example.com"})
    assert r.status_code == 200 and "token" not in r.text.lower().replace("reset token was written", "")
    token = next(rec.getMessage().split(": ")[-1] for rec in caplog.records if "Reset token" in rec.getMessage())

    assert client.post("/auth/reset-password", json={"token": token, "new_password": "NewPassw0rd"}).status_code == 200
    assert client.post("/auth/login", json={"identifier": "alice", "password": "Password1"}).status_code == 401
    assert client.post("/auth/login", json={"identifier": "alice", "password": "NewPassw0rd"}).status_code == 200
    # reusing the same token fails
    assert client.post("/auth/reset-password", json={"token": token, "new_password": "Another1234"}).status_code == 400


def test_forgot_password_does_not_reveal_unknown_emails(client, caplog):
    r = client.post("/auth/forgot-password", json={"email": "nobody@example.com"})
    assert r.status_code == 200
    assert not any("Reset token" in rec.getMessage() for rec in caplog.records)


def test_forgot_password_in_production_without_smtp_is_honest(client, monkeypatch):
    monkeypatch.setattr(get_settings(), "app_env", "production")
    r = client.post("/auth/forgot-password", json={"email": "alice@example.com"})
    assert r.status_code == 503
