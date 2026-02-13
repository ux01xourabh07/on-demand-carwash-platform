@echo off
echo Installing Tailwind CSS dependencies...
npm install -D tailwindcss postcss autoprefixer
npm install @heroicons/react

echo.
echo Tailwind CSS setup complete!
echo.
echo Next steps:
echo 1. Run: npm install
echo 2. Run: npm run dev
echo 3. Replace your existing components with the new Tailwind versions
echo.
echo Files created:
echo - tailwind.config.js
echo - postcss.config.js  
echo - src/components/ModernHomePage.jsx
echo - src/dashboards/ModernDashboardLayout.jsx
echo - src/auth/ModernLogin.jsx
echo.
echo Updated files:
echo - package.json (added dependencies)
echo - src/index.css (added Tailwind directives)
echo.
pause