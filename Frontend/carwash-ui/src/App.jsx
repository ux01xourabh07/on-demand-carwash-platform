import React from 'react';
import AppRoutes from './router/routes';
import { ToastProvider } from './components/Toast';
import { UserProvider } from './context/UserContext';

function App() {
  return (
    <UserProvider>
      <ToastProvider>
        <AppRoutes />
      </ToastProvider>
    </UserProvider>
  );
}

export default App;
