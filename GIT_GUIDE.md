# Git & GitHub Workflow Guide for Team Members

Welcome to the **Library Management System** repository!  
Please follow this guide so everyone works safely on separate branches instead of pushing directly to `main`.

> **Golden Rule:** Never commit or push directly to `main`. Always work on your own branch and open a **Pull Request (PR)** on GitHub when your work is ready.

---

## 1. First-Time Setup (Cloning the Repo)

If you don't have the project on your computer yet:

```bash
git clone https://github.com/senura-sandeepa/library-management-system.git
cd library-management-system
```

Check which branch you are on:

```bash
git branch
```

You should see `* main`.

---

## 2. How to Create a Branch

You can create a branch **either** from the **GitHub Web UI** or from your **Terminal**. Pick whichever is easier for you.

### Option A: Create a Branch Using the GitHub UI (Web Browser)

1. Open the repository on GitHub:  
   `https://github.com/senura-sandeepa/library-management-system`
2. Make sure the branch dropdown (top-left of the file list) says **`main`**.
3. Click the **`main`** branch dropdown.
4. Type your new branch name in the **"Find or create a branch..."** box (for example: `feature/book-search` or `fix/login-error`).
5. Click **`Create branch: <your-branch-name> from 'main'`**.

Now bring that new branch down to your computer:

```bash
git fetch origin
git checkout <your-branch-name>
```

*(Example: `git checkout feature/book-search`)*

---

### Option B: Create a Branch Using the Terminal

1. First, make sure you are on `main` and have the latest code:
   ```bash
   git checkout main
   git pull origin main
   ```
2. Create and switch to your new branch in one command:
   ```bash
   git checkout -b <your-branch-name>
   ```
   *(Example: `git checkout -b feature/book-search`)*

### Branch Naming Suggestions
- New feature: `feature/<short-name>` (e.g., `feature/member-registration`)
- Bug fix: `fix/<short-name>` (e.g., `fix/borrow-date-bug`)
- Docs/config: `chore/<short-name>` (e.g., `chore/update-readme`)

---

## 3. Switching Between Branches

To see all local branches (the one with `*` is your current branch):

```bash
git branch
```

To switch to an existing branch:

```bash
git checkout <branch-name>
```

*(Or with newer Git: `git switch <branch-name>`)*

---

## 4. Pulling Latest Changes (`git pull`)

Always pull the latest `main` before starting new work, or pull your current branch if someone else pushed to it.

```bash
# Pull latest changes for your current branch
git pull

# Or specifically pull latest main into your current branch
git pull origin main
```

---

## 5. Saving & Pushing Your Changes (`add`, `commit`, `push`)

Before committing, always check what branch you are on and which files changed:

```bash
git status
```

1. **Stage your changes** (prepare files for commit):
   ```bash
   # Stage all changed/new files
   git add .

   # OR stage a specific file
   git add path/to/file
   ```

2. **Commit your changes** with a clear message:
   ```bash
   git commit -m "feat: add book search endpoint"
   ```
   *(Common prefixes: `feat:`, `fix:`, `docs:`, `refactor:`, `chore:`)*

3. **Push to YOUR branch** (not `main`!):
   ```bash
   git push -u origin <your-branch-name>
   ```
   *(Example: `git push -u origin feature/book-search`)*

   > After the first push with `-u`, future pushes on the same branch only need:
   > ```bash
   > git push
   > ```

---

## 6. Opening a Pull Request (PR) on GitHub UI

Once your changes are pushed to your branch:

1. Go to `https://github.com/senura-sandeepa/library-management-system` in your browser.
2. You will usually see a yellow banner: **`<your-branch-name> had recent pushes`** → click **`Compare & pull request`**.
   - If you don't see the banner, go to the **`Pull requests`** tab → click **`New pull request`**.
   - Set **base:** `main` and **compare:** `<your-branch-name>`.
3. Add a clear title and short description of what you changed.
4. Click **`Create pull request`**.
5. Wait for review/approval before merging into `main`.

---

## 7. Common Mistakes & Quick Fixes

### "I made changes on `main` by mistake (haven't committed yet)"
Move your uncommitted changes to a new branch right away:
```bash
git checkout -b feature/my-changes
```
Your edits stay intact, and you are now safely off `main`.

### "My `git push` was rejected because the remote branch has newer commits"
Pull the remote changes first, resolve any conflicts if asked, then push again:
```bash
git pull origin <your-branch-name>
git push
```

### "I don't see a branch someone created on GitHub"
Refresh your local list of remote branches:
```bash
git fetch origin
git checkout <branch-name>
```

---

## 8. Quick Command Cheat Sheet

| Action | Command |
| :--- | :--- |
| Check current branch & changed files | `git status` |
| List local branches | `git branch` |
| Switch to `main` & update it | `git checkout main && git pull origin main` |
| Create & switch to a new branch | `git checkout -b feature/my-task` |
| Fetch new branches from GitHub UI | `git fetch origin` |
| Switch to an existing branch | `git checkout <branch-name>` |
| Stage all changes | `git add .` |
| Commit staged changes | `git commit -m "your message"` |
| Push branch to GitHub (first time) | `git push -u origin <branch-name>` |
| Push branch to GitHub (after first time) | `git push` |
