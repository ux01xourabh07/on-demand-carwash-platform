import React from 'react';
import { Box, Typography } from '@mui/material';
import background from '../assets/HomePage.png'; // adjust if needed

const BackgroundLayout = ({ children }) => {
  return (
    <Box
      sx={{
        position: 'fixed',
        top: 0,
        left: 0,
        width: '100vw',
        height: '100vh',
        backgroundImage: `url(${background})`,
        backgroundSize: 'cover',
        backgroundPosition: 'center',
        color: '#fff',
        zIndex: -1,
      }}
    >
      

      {/* 🔳 Dark overlay container */}
      <Box
        sx={{
          width: '100vw',
          height: '100vh',
          backgroundColor: 'rgba(0, 0, 0, 0.5)',
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          justifyContent: 'center',
          textAlign: 'center',
          px: 2,
        }}
      >
        {children}
      </Box>
    </Box>
  );
};

export default BackgroundLayout;
