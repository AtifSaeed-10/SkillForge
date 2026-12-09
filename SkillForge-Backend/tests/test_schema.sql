-- TEST DATABASE ONLY. Used by tests/conftest.py against a database whose name ends in "_test".
-- Never run this against skillforge_db. It mirrors the real schema (see README) so tests
-- can run without touching your development data. Constraints below are reasonable
-- assumptions (the real DB's constraints were not provided).
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;

CREATE TABLE users (
  user_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  full_name varchar(255) NOT NULL, username varchar(255) NOT NULL UNIQUE, email varchar(255) NOT NULL UNIQUE,
  password_hash text NOT NULL, is_active boolean NOT NULL DEFAULT true,
  created_at timestamptz NOT NULL DEFAULT now(), updated_at timestamptz NOT NULL DEFAULT now());
CREATE TABLE careers (
  career_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY, title varchar(255) NOT NULL, slug varchar(255) NOT NULL UNIQUE,
  description text, icon varchar(255), is_active boolean NOT NULL DEFAULT true, created_at timestamptz NOT NULL DEFAULT now());
CREATE TABLE skill_levels (
  level_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY, name varchar(255) NOT NULL UNIQUE, description text);
CREATE TABLE roadmaps (
  roadmap_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  career_id bigint NOT NULL REFERENCES careers, level_id bigint NOT NULL REFERENCES skill_levels,
  title varchar(255) NOT NULL, description text, estimated_hours integer, is_published boolean NOT NULL DEFAULT true,
  created_at timestamptz NOT NULL DEFAULT now());
CREATE TABLE roadmap_nodes (
  node_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  roadmap_id bigint NOT NULL REFERENCES roadmaps ON DELETE CASCADE,
  parent_node_id bigint REFERENCES roadmap_nodes, node_code varchar(255) NOT NULL, title varchar(255) NOT NULL,
  description text, node_type varchar(50) NOT NULL DEFAULT 'skill' CHECK (node_type IN ('module','skill','project','milestone')),
  sort_order integer NOT NULL DEFAULT 0, estimated_hours integer, is_required boolean NOT NULL DEFAULT true,
  created_at timestamptz NOT NULL DEFAULT now(), UNIQUE (roadmap_id, node_code));
CREATE TABLE node_prerequisites (
  node_id bigint NOT NULL REFERENCES roadmap_nodes ON DELETE CASCADE,
  prerequisite_node_id bigint NOT NULL REFERENCES roadmap_nodes ON DELETE CASCADE,
  created_at timestamptz NOT NULL DEFAULT now(), PRIMARY KEY (node_id, prerequisite_node_id));
CREATE TABLE learning_resources (
  resource_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY, title varchar(255) NOT NULL, description text,
  resource_type varchar(50) NOT NULL CHECK (resource_type IN ('video','course','documentation','article','book','practice')),
  url text NOT NULL, provider varchar(255), is_free boolean NOT NULL DEFAULT true, created_at timestamptz NOT NULL DEFAULT now());
CREATE TABLE node_resources (
  node_id bigint NOT NULL REFERENCES roadmap_nodes ON DELETE CASCADE,
  resource_id bigint NOT NULL REFERENCES learning_resources ON DELETE CASCADE,
  sort_order integer NOT NULL DEFAULT 0, PRIMARY KEY (node_id, resource_id));
CREATE TABLE user_roadmap_enrollments (
  enrollment_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id bigint NOT NULL REFERENCES users ON DELETE CASCADE, roadmap_id bigint NOT NULL REFERENCES roadmaps ON DELETE CASCADE,
  enrolled_at timestamptz NOT NULL DEFAULT now(),
  status varchar(50) NOT NULL DEFAULT 'active' CHECK (status IN ('active','completed','paused')),
  completed_at timestamptz, UNIQUE (user_id, roadmap_id));
CREATE TABLE user_node_progress (
  progress_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id bigint NOT NULL REFERENCES users ON DELETE CASCADE, node_id bigint NOT NULL REFERENCES roadmap_nodes ON DELETE CASCADE,
  status varchar(50) NOT NULL DEFAULT 'not_started' CHECK (status IN ('not_started','started','completed')),
  started_at timestamptz, completed_at timestamptz, updated_at timestamptz NOT NULL DEFAULT now(), UNIQUE (user_id, node_id));
CREATE TABLE weekly_goals (
  goal_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY, user_id bigint NOT NULL REFERENCES users ON DELETE CASCADE,
  week_start date NOT NULL, target_hours numeric NOT NULL DEFAULT 5, completed_hours numeric NOT NULL DEFAULT 0,
  created_at timestamptz NOT NULL DEFAULT now(), UNIQUE (user_id, week_start));

-- ---- minimal seed used by the tests ----
INSERT INTO careers (title, slug, description, is_active) VALUES
  ('Software Engineer','software-engineer','Build software',true),
  ('AI Engineer','ai-engineer','Build AI systems',true),
  ('Retired Career','retired','Hidden',false);
INSERT INTO skill_levels (name) VALUES ('Beginner'),('Intermediate');
INSERT INTO roadmaps (career_id, level_id, title, estimated_hours, is_published) VALUES
  (1,1,'SWE Beginner',40,true),      -- id 1: the main roadmap under test
  (1,2,'SWE Intermediate',80,true),  -- id 2
  (2,1,'AI Beginner',50,true),       -- id 3
  (1,1,'SWE Draft',10,false);        -- id 4: unpublished
INSERT INTO roadmap_nodes (roadmap_id,parent_node_id,node_code,title,node_type,sort_order,estimated_hours,is_required) VALUES
  (1,NULL,'M1','Programming Basics','module',1,NULL,true),   -- node 1
  (1,1,'S1','Variables','skill',1,5,true),                   -- node 2
  (1,1,'S2','Control Flow','skill',2,7,true),                -- node 3 (needs S1)
  (1,NULL,'P1','Capstone Project','project',2,20,false),     -- node 4 (optional)
  (2,NULL,'M1','Intermediate Module','module',1,10,true),    -- node 5
  (4,NULL,'D1','Draft Node','skill',1,1,true);               -- node 6 (unpublished roadmap)
INSERT INTO node_prerequisites (node_id, prerequisite_node_id) VALUES (3,2);
INSERT INTO learning_resources (title, resource_type, url, provider, is_free) VALUES
  ('Python Docs','documentation','https://docs.python.org','python.org',true),
  ('Intro Video','video','https://example.com/v','YouTube',true);
INSERT INTO node_resources (node_id, resource_id, sort_order) VALUES (2,2,2),(2,1,1);
