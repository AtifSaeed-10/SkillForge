"""READ-ONLY check: do the SQLAlchemy models match the real PostgreSQL schema?

Run from SkillForge-Backend/ :   python -m scripts.check_schema
It only reads catalog metadata. It never creates, alters or deletes anything.
"""
import sys

from sqlalchemy import inspect, text

import app.models  # noqa: F401  (registers all models)
from app.db.database import Base, engine


def main() -> int:
    problems = 0
    insp = inspect(engine)
    db_tables = set(insp.get_table_names())
    with engine.connect() as conn:
        print("Connected to:", conn.execute(text("select current_database()")).scalar())
        identity = {(t, c): (i, d) for t, c, i, d in conn.execute(text(
            "select table_name, column_name, is_identity, column_default from information_schema.columns "
            "where table_schema='public'"))}

    for name, table in Base.metadata.tables.items():
        if name not in db_tables:
            print(f"[MISSING TABLE] {name}"); problems += 1; continue
        db_cols = {c["name"]: c for c in insp.get_columns(name)}
        for col in table.columns:
            if col.name not in db_cols:
                print(f"[MISSING COLUMN] {name}.{col.name} (model has it, database does not)"); problems += 1
            elif db_cols[col.name]["nullable"] != col.nullable and not col.primary_key:
                print(f"[NULLABLE MISMATCH] {name}.{col.name}: db={db_cols[col.name]['nullable']} model={col.nullable}")
                problems += 1
        extra = set(db_cols) - {c.name for c in table.columns}
        for c in sorted(extra):
            print(f"[INFO] {name}.{c} exists in the database but is not mapped (fine unless NOT NULL without default)")
        # auto-generated primary keys must be IDENTITY/serial, or INSERTs will fail
        single_pk = [c for c in table.primary_key.columns if table.primary_key.columns.keys() == [c.name]]
        for c in single_pk:
            is_id, default = identity.get((name, c.name), ("NO", None))
            if is_id != "YES" and not default and name in {"users", "user_roadmap_enrollments", "user_node_progress", "weekly_goals"}:
                print(f"[PK NOT AUTO-GENERATED] {name}.{c.name} has no IDENTITY/default: inserts will fail"); problems += 1
    for t in sorted(db_tables - set(Base.metadata.tables)):
        print(f"[INFO] table '{t}' is in the database but not mapped")

    print("\nRESULT:", "schema matches the models" if not problems else f"{problems} problem(s) found")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
