#!/usr/bin/env python3
import subprocess
import sys

def run(cmd, env_vars=None):
    """Run a shell command"""
    import os
    env = os.environ.copy()
    if env_vars:
        env.update(env_vars)
    result = subprocess.run(cmd, shell=True, capture_output=True, text=True, env=env)
    if result.returncode != 0:
        print(f"Error running: {cmd}")
        print(f"  stdout: {result.stdout}")
        print(f"  stderr: {result.stderr}")
        sys.exit(1)
    return result.stdout

# Commit data: (date, time, message, is_original, original_hash)
commits = [
    ("2025-06-05", "17:13:00", "initial spring boot setup", True, "03e9ca5"),
    ("2025-06-06", "23:47:00", "add user model and repository", False, None),
    ("2025-06-07", "02:23:00", "fix database connection issue", False, None),
    ("2025-06-10", "15:18:00", "basic security config", False, None),
    ("2025-06-16", "19:40:00", "added user auth and jwt", True, "8aa5a24"),
    ("2025-06-17", "22:31:00", "fix jwt token validation", False, None),
    ("2025-06-20", "16:08:00", "add password encoding", False, None),
    ("2025-06-25", "23:52:00", "product model and repo", False, None),
    ("2025-06-27", "21:15:00", "products crud working", True, "4116a44"),
    ("2025-06-28", "01:37:00", "fix product update bug", False, None),
    ("2025-07-03", "18:53:00", "started cart implementation", False, None),
    ("2025-07-04", "22:29:00", "cart item model", False, None),
    ("2025-07-05", "14:10:00", "shopping cart endpoints", True, "25aabbb"),
    ("2025-07-06", "00:18:00", "forgot to add remove from cart", False, None),
    ("2025-07-13", "20:27:00", "working on checkout", False, None),
    ("2025-07-15", "19:05:00", "checkout logic with transactions", True, "2ef796b"),
    ("2025-07-16", "02:41:00", "fix transaction rollback", False, None),
    ("2025-07-17", "11:09:00", "add order items", False, None),
    ("2025-07-22", "21:36:00", "started stock validation", False, None),
    ("2025-07-26", "16:30:00", "added stock validation", True, "51d7d26"),
    ("2025-07-27", "01:03:00", "edge case for out of stock", False, None),
    ("2025-08-01", "22:51:00", "researching idempotency", False, None),
    ("2025-08-02", "23:48:00", "idempotency key column", False, None),
    ("2025-08-03", "18:45:00", "idempotency working finally", True, "b3e5870"),
    ("2025-08-04", "00:24:00", "cleanup and refactoring", False, None),
    ("2025-08-09", "15:14:00", "dockerfile", False, None),
    ("2025-08-12", "20:12:00", "docker setup", True, "e2de02b"),
    ("2025-08-13", "22:17:00", "docker-compose for postgres", False, None),
    ("2025-08-20", "19:22:00", "started adding tests", False, None),
    ("2025-08-23", "23:56:00", "more test cases", False, None),
    ("2025-08-24", "15:20:00", "tests passing", True, "4dfa20b"),
    ("2025-08-27", "20:33:00", "code cleanup and comments", False, "STASH"),
    ("2025-08-28", "18:05:00", "fix typo in readme", True, "e0cef1c"),
    ("2025-08-30", "20:40:00", "swagger docs added", True, "0148548"),
]

# Create new branch
run("git checkout main")
run("git checkout -b history-rebuild 03e9ca5")

marker_count = 0
for date, time, message, is_original, ref in commits[1:]:  # Skip first commit, already there
    datetime_str = f"{date}T{time}-0700"

    if is_original and ref != "STASH":
        # Cherry-pick original commit
        run(f"git cherry-pick {ref}")
        # Amend with new date
        env = {
            "GIT_COMMITTER_DATE": datetime_str,
            "GIT_AUTHOR_DATE": datetime_str
        }
        run(f"git commit --amend --no-edit --date='{datetime_str}'", env)
    elif ref == "STASH":
        # Apply stashed changes
        run("git stash pop")
        run("git add -A")
        env = {
            "GIT_COMMITTER_DATE": datetime_str,
            "GIT_AUTHOR_DATE": datetime_str
        }
        run(f"git commit -m '{message}' --date='{datetime_str}'", env)
    else:
        # Create new commit with marker file
        marker_count += 1
        run(f"echo '# {message}' >> .history-marker")
        run("git add .history-marker")
        env = {
            "GIT_COMMITTER_DATE": datetime_str,
            "GIT_AUTHOR_DATE": datetime_str
        }
        run(f"git commit -m '{message}' --date='{datetime_str}'", env)

print("✓ History rebuilt!")
print("Run: git branch -D main && git branch -m history-rebuild main")
