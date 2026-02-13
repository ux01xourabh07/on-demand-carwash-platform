import React, { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { useUser } from "../context/UserContext";
import {
  Bars3Icon,
  XMarkIcon,
  ArrowRightOnRectangleIcon,
  HomeIcon,
  UserCircleIcon,
  TruckIcon,
  ClipboardDocumentListIcon,
  CreditCardIcon,
  UsersIcon,
  Cog6ToothIcon,
} from "@heroicons/react/24/outline";

// Import existing components
import AddOnsManagement from "../admin/AddOnsManagement";
import WasherManagement from "../admin/WasherManagement";
import CustomerManagement from "../admin/CustomerManagement";
import PlanManagement from "../admin/PlanManagement";
import OrderManagement from "../admin/OrderManagement";
import CarManagement from "../admin/CarManagement";
import CarManagementView from "../customer/CarManagementView";
import CustomerProfile from "../customer/CustomerProfile";
import CustomerOrders from "../customer/CustomerOrder";
import OrderHistory from "../customer/OrderHistory";
import AdminManagement from "../admin/AdminManagement";
import PaymentManagement from "../admin/PaymentManagement";
import AvailableOrders from "../washer/AvailableOrders";
import AcceptedOrders from "../washer/AcceptedOrders";
import WasherProfile from "../washer/WasherProfile";
import ErrorBoundary from "../context/ErrorBoundary";

const DashboardLayout = ({ role }) => {
  const { logout } = useUser();
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const username = localStorage.getItem("username");

  const getIcon = (label) => {
    const iconMap = {
      Profile: UserCircleIcon,
      Plans: ClipboardDocumentListIcon,
      "Add-Ons": Cog6ToothIcon,
      Orders: ClipboardDocumentListIcon,
      Cars: TruckIcon,
      "My Cars": TruckIcon,
      Washers: UsersIcon,
      Customers: UsersIcon,
      Payments: CreditCardIcon,
      Admins: UsersIcon,
      "Available Orders": ClipboardDocumentListIcon,
      "Accepted Orders": ClipboardDocumentListIcon,
      "My Orders": ClipboardDocumentListIcon,
      "Order History": ClipboardDocumentListIcon,
      "My Profile": UserCircleIcon,
    };
    return iconMap[label] || ClipboardDocumentListIcon;
  };

  const tabsByRole = {
    ADMIN: [
      { label: "Plans", component: <PlanManagement /> },
      { label: "Add-Ons", component: <AddOnsManagement /> },
      { label: "Orders", component: <OrderManagement /> },
      { label: "Cars", component: <CarManagement /> },
      { label: "Washers", component: <WasherManagement /> },
      { label: "Customers", component: <CustomerManagement /> },
      { label: "Payments", component: <PaymentManagement /> },
      { label: "Admins", component: <AdminManagement /> },
    ],
    CUSTOMER: [
      { label: "Profile", component: <CustomerProfile /> },
      { label: "My Cars", component: <CarManagementView /> },
      {
        label: "My Orders",
        component: (
          <ErrorBoundary>
            <CustomerOrders customerUsername={username} />
          </ErrorBoundary>
        ),
      },
      {
        label: "Order History",
        component: (
          <ErrorBoundary>
            <OrderHistory customerUsername={username} />
          </ErrorBoundary>
        ),
      },
    ],
    WASHER: [
      {
        label: "Available Orders",
        component: <AvailableOrders washerUsername={username} />,
      },
      {
        label: "Accepted Orders",
        component: <AcceptedOrders washerUsername={username} />,
      },
      {
        label: "My Profile",
        component: <WasherProfile washerUsername={username} />,
      },
    ],
  };

  const tabs = tabsByRole[role] || [];
  const tabFromQuery = parseInt(searchParams.get("tab") || "0", 10);
  const [activeTab, setActiveTab] = useState(
    isNaN(tabFromQuery) ? 0 : tabFromQuery
  );

  useEffect(() => {
    const handleBack = () => {
      if (!localStorage.getItem("token")) {
        navigate("/login", { replace: true });
      }
    };
    window.addEventListener("popstate", handleBack);
    return () => window.removeEventListener("popstate", handleBack);
  }, [navigate]);

  const handleLogout = () => {
    logout();
    navigate("/login", { replace: true });
  };

  const handleTabChange = (index) => {
    setActiveTab(index);
    setSearchParams({ tab: index });
    setSidebarOpen(false);
  };

  const getRoleColor = (role) => {
    const colors = {
      ADMIN: "bg-red-600",
      CUSTOMER: "bg-blue-600",
      WASHER: "bg-green-600",
    };
    return colors[role] || "bg-gray-600";
  };

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Mobile sidebar backdrop */}
      {sidebarOpen && (
        <div
          className="fixed inset-0 bg-black/50 z-40 lg:hidden"
          onClick={() => setSidebarOpen(false)}
        />
      )}

      {/* Sidebar */}
      <div
        className={`fixed inset-y-0 left-0 z-50 w-56 bg-white shadow-xl transform transition-transform duration-300 ease-in-out lg:translate-x-0 flex flex-col ${
          sidebarOpen ? "translate-x-0" : "-translate-x-full"
        }`}
      >
        {/* Sidebar Header */}
        <div className={`${getRoleColor(role)} p-6 text-white`}>
          <div className="flex items-center justify-between">
            <button
              onClick={() => navigate("/")}
              className="flex items-center space-x-2 hover:bg-white/10 rounded-lg p-2 transition-colors"
            >
              <TruckIcon className="w-8 h-8" />
              <div>
                <h2 className="text-xl font-bold">SparkWash</h2>
                <p className="text-sm opacity-90">{role} Dashboard</p>
              </div>
            </button>
            <button
              onClick={() => setSidebarOpen(false)}
              className="lg:hidden p-1 rounded-md hover:bg-white/20"
            >
              <XMarkIcon className="w-6 h-6" />
            </button>
          </div>
          <div className="mt-4 p-3 bg-white/20 rounded-lg">
            <p className="text-sm font-medium">{username}</p>
            <p className="text-xs opacity-75">Welcome back!</p>
          </div>
        </div>

        {/* Navigation */}
        <nav
          className="p-4 space-y-2 overflow-y-auto"
          style={{ height: "calc(100vh - 300px)" }}
        >
          {tabs.map((tab, index) => {
            const IconComponent = getIcon(tab.label);
            return (
              <button
                key={index}
                onClick={() => handleTabChange(index)}
                className={`w-full flex items-center space-x-3 px-4 py-3 rounded-lg text-left transition-all duration-200 ${
                  activeTab === index
                    ? "bg-blue-50 text-blue-700 border-r-4 border-blue-500"
                    : "text-gray-600 hover:bg-gray-50 hover:text-gray-900"
                }`}
              >
                <IconComponent className="w-5 h-5" />
                <span className="font-medium">{tab.label}</span>
              </button>
            );
          })}
        </nav>

        {/* Sidebar Footer - Always visible */}
        <div className="p-4 border-t border-gray-200 mt-auto">
          <button
            onClick={handleLogout}
            className="w-full flex items-center space-x-3 px-4 py-3 text-red-600 hover:bg-red-50 rounded-lg transition-colors duration-200"
          >
            <ArrowRightOnRectangleIcon className="w-5 h-5" />
            <span>Logout</span>
          </button>
        </div>
      </div>

      {/* Main Content */}
      <div className="lg:ml-56">
        {/* Top Bar */}
        <header className="bg-white shadow-sm border-b border-gray-200">
          <div className="flex items-center justify-between px-6 py-4">
            <div className="flex items-center space-x-4">
              <button
                onClick={() => setSidebarOpen(true)}
                className="lg:hidden p-2 rounded-md text-gray-600 hover:bg-gray-100"
              >
                <Bars3Icon className="w-6 h-6" />
              </button>
              <div>
                <h1 className="text-2xl font-bold text-gray-900">
                  {tabs[activeTab]?.label || "Dashboard"}
                </h1>
                <p className="text-sm text-gray-500">
                  Manage your {role.toLowerCase()} activities
                </p>
              </div>
            </div>

            <div className="flex items-center space-x-4">
              <div className="hidden sm:block text-right">
                <p className="text-sm font-medium text-gray-900">{username}</p>
                <p className="text-xs text-gray-500">{role}</p>
              </div>
              <div
                className={`w-10 h-10 rounded-full ${getRoleColor(
                  role
                )} flex items-center justify-center text-white font-bold`}
              >
                {username?.charAt(0).toUpperCase()}
              </div>
            </div>
          </div>
        </header>

        {/* Page Content */}
        <main className="p-6">
          <div className="max-w-7xl mx-auto">
            {tabs[activeTab]?.component || (
              <div className="text-center py-12">
                <h3 className="text-lg font-medium text-gray-900">
                  Welcome to your dashboard
                </h3>
                <p className="text-gray-500 mt-2">
                  Select an option from the sidebar to get started.
                </p>
              </div>
            )}
          </div>
        </main>
      </div>
    </div>
  );
};

export default DashboardLayout;
