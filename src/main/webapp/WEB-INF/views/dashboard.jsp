<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/security/tags" prefix="sec" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - MobileFix</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        body {
            background-color: #f8f9fa;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        .navbar {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
        }
        .navbar-brand {
            font-weight: bold;
            font-size: 20px;
            color: white !important;
        }
        .nav-link {
            color: rgba(255, 255, 255, 0.8) !important;
            transition: color 0.3s;
        }
        .nav-link:hover {
            color: white !important;
        }
        .dashboard-container {
            padding: 30px 0;
            min-height: calc(100vh - 60px);
        }
        .card {
            border: none;
            border-radius: 8px;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
            transition: transform 0.3s, box-shadow 0.3s;
            margin-bottom: 20px;
        }
        .card:hover {
            transform: translateY(-5px);
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.15);
        }
        .card-header {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border-radius: 8px 8px 0 0;
            padding: 20px;
            border: none;
        }
        .card-header h5 {
            margin: 0;
            font-weight: bold;
        }
        .btn-primary {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            border: none;
        }
        .btn-primary:hover {
            background: linear-gradient(135deg, #5568d3 0%, #63398a 100%);
        }
        .welcome-banner {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 30px;
            border-radius: 8px;
            margin-bottom: 30px;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
        }
        .welcome-banner h2 {
            margin: 0;
            font-weight: bold;
            font-size: 28px;
        }
        .welcome-banner p {
            margin: 10px 0 0 0;
            opacity: 0.9;
        }
        .badge-role {
            display: inline-block;
            padding: 5px 15px;
            background: rgba(255, 255, 255, 0.2);
            border-radius: 20px;
            font-size: 12px;
            font-weight: 600;
            margin-top: 10px;
        }
        .action-btn {
            margin-right: 5px;
            margin-bottom: 5px;
        }
        .table {
            margin-bottom: 0;
        }
        .status-badge {
            padding: 5px 10px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: 500;
        }
        .status-pending {
            background-color: #fff3cd;
            color: #856404;
        }
        .status-in-progress {
            background-color: #d1ecf1;
            color: #0c5460;
        }
        .status-ready {
            background-color: #d4edda;
            color: #155724;
        }
        .status-delivered {
            background-color: #d4edda;
            color: #155724;
        }
        .status-canceled {
            background-color: #f8d7da;
            color: #721c24;
        }
        .info-section {
            background: white;
            padding: 20px;
            border-radius: 8px;
            margin-bottom: 20px;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
        }
        .info-item {
            margin-bottom: 15px;
            border-bottom: 1px solid #eee;
            padding-bottom: 15px;
        }
        .info-item:last-child {
            border-bottom: none;
            margin-bottom: 0;
        }
        .info-label {
            font-weight: 600;
            color: #667eea;
            font-size: 12px;
            text-transform: uppercase;
            margin-bottom: 5px;
        }
        .info-value {
            color: #333;
            font-size: 16px;
        }
    </style>
</head>
<body>
    <!-- Navigation Bar -->
    <nav class="navbar navbar-expand-lg navbar-dark">
        <div class="container-fluid">
            <a class="navbar-brand" href="/">
                <i class="fas fa-tools"></i> MobileFix
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="navbarNav">
                <ul class="navbar-nav ms-auto">
                    <li class="nav-item">
                        <span class="nav-link">
                            <sec:authentication property="principal.username" />
                        </span>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="/logout">
                            <i class="fas fa-sign-out-alt"></i> Logout
                        </a>
                    </li>
                </ul>
            </div>
        </div>
    </nav>

    <!-- Main Container -->
    <div class="dashboard-container">
        <div class="container-fluid">
            <!-- Welcome Banner -->
            <div class="welcome-banner">
                <h2>Welcome to MobileFix</h2>
                <p>Mobile Device Repair Management System</p>
                <div class="badge-role">
                    <sec:authorize access="hasRole('USER')">👤 Customer Portal</sec:authorize>
                    <sec:authorize access="hasRole('TECH')">🔧 Technician Portal</sec:authorize>
                    <sec:authorize access="hasRole('ADMIN')">⚙️ Administrator Portal</sec:authorize>
                </div>
            </div>

            <!-- USER Dashboard -->
            <sec:authorize access="hasRole('USER')">
            <div class="row">
                <div class="col-md-8">
                    <div class="card">
                        <div class="card-header">
                            <h5><i class="fas fa-list"></i> My Repair Orders</h5>
                        </div>
                        <div class="card-body">
                            <p class="text-muted"><i class="fas fa-info-circle"></i> Connect to the API to view your repair orders at <code>/api/orders</code></p>
                            <a href="/api/orders" class="btn btn-primary btn-sm">
                                <i class="fas fa-external-link-alt"></i> View Orders via API
                            </a>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card">
                        <div class="card-header">
                            <h5><i class="fas fa-plus-circle"></i> Create New Order</h5>
                        </div>
                        <div class="card-body info-section">
                            <div class="info-item">
                                <div class="info-label">Coming Soon</div>
                                <div class="info-value">Web form interface will be available soon for creating repair orders</div>
                            </div>
                            <div class="info-item">
                                <div class="info-label">API Endpoint</div>
                                <div class="info-value"><code>POST /api/orders</code></div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            </sec:authorize>

            <!-- TECH Dashboard -->
            <sec:authorize access="hasRole('TECH')">
            <div class="row">
                <div class="col-md-8">
                    <div class="card">
                        <div class="card-header">
                            <h5><i class="fas fa-tasks"></i> Assigned Orders</h5>
                        </div>
                        <div class="card-body">
                            <p class="text-muted"><i class="fas fa-info-circle"></i> View your assigned repair orders at <code>/api/orders</code></p>
                            <a href="/api/orders" class="btn btn-primary btn-sm">
                                <i class="fas fa-external-link-alt"></i> View Assigned Orders
                            </a>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card">
                        <div class="card-header">
                            <h5><i class="fas fa-tools"></i> Quick Status</h5>
                        </div>
                        <div class="card-body info-section">
                            <div class="info-item">
                                <div class="info-label">Role</div>
                                <div class="info-value">Repair Technician</div>
                            </div>
                            <div class="info-item">
                                <div class="info-label">Available Actions</div>
                                <div class="info-value">
                                    <ul style="margin: 0; padding-left: 20px;">
                                        <li>Update order status</li>
                                        <li>Add technical notes</li>
                                        <li>View order details</li>
                                    </ul>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            </sec:authorize>

            <!-- ADMIN Dashboard -->
            <sec:authorize access="hasRole('ADMIN')">
            <div class="row">
                <div class="col-md-4">
                    <div class="card">
                        <div class="card-header">
                            <h5><i class="fas fa-list"></i> All Orders</h5>
                        </div>
                        <div class="card-body">
                            <p class="text-muted">Manage all repair orders in the system</p>
                            <a href="/api/orders" class="btn btn-primary btn-sm">
                                <i class="fas fa-external-link-alt"></i> View All Orders
                            </a>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card">
                        <div class="card-header">
                            <h5><i class="fas fa-mobile-alt"></i> Device Catalog</h5>
                        </div>
                        <div class="card-body">
                            <p class="text-muted">Manage mobile device inventory</p>
                            <a href="/api/devices" class="btn btn-primary btn-sm">
                                <i class="fas fa-external-link-alt"></i> Manage Devices
                            </a>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card">
                        <div class="card-header">
                            <h5><i class="fas fa-users"></i> User Management</h5>
                        </div>
                        <div class="card-body">
                            <p class="text-muted">Create and manage system users</p>
                            <a href="/api/users" class="btn btn-primary btn-sm">
                                <i class="fas fa-external-link-alt"></i> Manage Users
                            </a>
                        </div>
                    </div>
                </div>
            </div>

            <div class="card" style="margin-top: 20px;">
                <div class="card-header">
                    <h5><i class="fas fa-cog"></i> System Information</h5>
                </div>
                <div class="card-body info-section">
                    <div class="info-item">
                        <div class="info-label">Available API Endpoints</div>
                        <div class="info-value">
                            <code>GET/POST /api/orders</code><br>
                            <code>GET/POST /api/devices</code><br>
                            <code>GET/POST /api/users</code>
                        </div>
                    </div>
                    <div class="info-item">
                        <div class="info-label">H2 Database Console</div>
                        <div class="info-value">
                            <a href="/h2-console" target="_blank">Access H2 Console</a>
                        </div>
                    </div>
                    <div class="info-item">
                        <div class="info-label">API Documentation</div>
                        <div class="info-value">Refer to README.md for complete API documentation</div>
                    </div>
                </div>
            </div>
            </sec:authorize>

            <!-- API Documentation Card (All Roles) -->
            <div class="card" style="margin-top: 20px;">
                <div class="card-header">
                    <h5><i class="fas fa-book"></i> API Documentation</h5>
                </div>
                <div class="card-body">
                    <p>MobileFix provides a comprehensive RESTful API. All endpoints support:</p>
                    <ul>
                        <li>Standard HTTP methods (GET, POST, PUT, DELETE)</li>
                        <li>JSON request/response format</li>
                        <li>Proper HTTP status codes (200, 201, 204, 400, 403, 404, 409, 500)</li>
                        <li>Role-based authorization</li>
                    </ul>
                    <div style="margin-top: 15px;">
                        <strong>Example:</strong>
                        <pre><code>curl -X GET http://localhost:8080/api/orders \
  -H "Authorization: Bearer &lt;token&gt;"</code></pre>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
