package com.platform.bookingsystem.auth.entity;

    public enum Role {

        // Public users who register and book services on the platform.
        CUSTOMER,

        // Platform owner with complete control over platform-level operations,
        // stores, administrators, subscriptions, and platform configuration.
        PLATFORM_ADMIN,

        // Authorized platform-level administrator who manages operational tasks
        // with permissions granted by the PLATFORM_ADMIN.
        ADMIN,

        // Store owner or authorized store manager who manages their own store,
        // services, bookings, schedules, and store employees.
        STORE_ADMIN,

        // Employees working under a store who access only the features
        // and operations permitted by their STORE_ADMIN.
        STORE_EMPLOYEE
    }
