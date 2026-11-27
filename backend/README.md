# backend/

Intentionally empty. OpenStream does not copy or modify the upstream backend; it is
added as an **untouched git submodule** so upstream updates can be pulled in without
merge conflicts:

    git submodule add <UPSTREAM_REPO_URL> backend/upstream
    git submodule update --init

See `docs/UPSTREAM_SYNC.md` for how to start it and how to update it.
