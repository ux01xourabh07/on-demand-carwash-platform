# Git Setup Guide

## Initial Repository Setup

### 1. Initialize Git Repository
```bash
git init
git add .
git commit -m "Initial commit: On-Demand Car Wash Platform"
```

### 2. Create GitHub Repository
1. Go to https://github.com/new
2. Repository name: `on-demand-carwash-platform`
3. Description: `Microservices-based car wash booking platform connecting customers with professional washers`
4. Choose Public or Private
5. Do NOT initialize with README (we already have one)
6. Click "Create repository"

### 3. Connect Local to Remote
```bash
git remote add origin https://github.com/<your-username>/on-demand-carwash-platform.git
git branch -M main
git push -u origin main
```

## Branch Strategy

### Main Branches
- `main` - Production-ready code
- `develop` - Development branch

### Feature Branches
```bash
# Create feature branch
git checkout -b feature/<feature-name>

# Work on feature
git add .
git commit -m "feat: <description>"

# Push feature branch
git push origin feature/<feature-name>
```

### Commit Message Convention
- `feat:` - New feature
- `fix:` - Bug fix
- `docs:` - Documentation changes
- `refactor:` - Code refactoring
- `test:` - Adding tests
- `chore:` - Maintenance tasks

## Useful Git Commands

```bash
# Check status
git status

# View commit history
git log --oneline

# Create and switch to new branch
git checkout -b <branch-name>

# Switch branches
git checkout <branch-name>

# Pull latest changes
git pull origin main

# Merge branch
git merge <branch-name>

# Delete local branch
git branch -d <branch-name>

# Delete remote branch
git push origin --delete <branch-name>
```

## Before First Push

1. Review `.gitignore` file
2. Remove sensitive data (API keys, passwords)
3. Update README with your repository URL
4. Ensure all services build successfully
5. Test basic functionality
