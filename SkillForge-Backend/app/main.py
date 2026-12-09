import logging

from fastapi import FastAPI, Request
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from sqlalchemy import text
from sqlalchemy.exc import OperationalError, SQLAlchemyError

from app.core.config import get_settings
from app.core.dependencies import DbSession
from app.routers import auth, careers, goals, nodes, progress, roadmaps, users

log = logging.getLogger("skillforge")
settings = get_settings()

app = FastAPI(
    title="SkillForge API",
    version="1.0.0",
    description="Backend for the SkillForge CS learning & career roadmap app.",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.cors_origin_list,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.exception_handler(OperationalError)
async def db_unavailable(_: Request, exc: OperationalError):
    log.error("Database connection problem: %s", exc.orig)
    return JSONResponse(status_code=503, content={"detail": "Database is currently unavailable. Please try again later."})


@app.exception_handler(SQLAlchemyError)
async def db_error(_: Request, exc: SQLAlchemyError):
    log.exception("Unexpected database error")
    return JSONResponse(status_code=500, content={"detail": "Internal database error"})


@app.get("/health", tags=["Health"])
def health(db: DbSession):
    """Checks that the API is up AND can reach PostgreSQL."""
    db.execute(text("SELECT 1"))
    return {"status": "ok", "database": "connected"}


for r in (auth.router, careers.router, roadmaps.router, nodes.router, users.router, progress.router, goals.router):
    app.include_router(r)
