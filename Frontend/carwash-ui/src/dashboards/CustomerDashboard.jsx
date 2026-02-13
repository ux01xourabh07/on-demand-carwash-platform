import React, { useEffect, useState } from 'react';
import CustomerAPI from '../api/customerApi';
import { Box, Typography, Avatar, CircularProgress } from '@mui/material';
import DashboardLayout from './DashboardLayout';

function CustomerDashboard() {
  return (
    <DashboardLayout role="CUSTOMER" />
);
}

export default CustomerDashboard;
