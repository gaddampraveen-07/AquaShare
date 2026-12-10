# AquaShare – Entity Relationship Diagram (30 Tables)

```mermaid
erDiagram
    users ||--o{ user_roles : has
    roles ||--o{ user_roles : assigned_to
    users ||--o{ refresh_tokens : owns
    users ||--o{ password_reset_tokens : requests
    users ||--o{ notifications : receives
    users ||--o{ audit_logs : performs
    users ||--o{ announcements : publishes

    users ||--o{ apartments : manages
    apartments ||--o{ apartment_blocks : contains
    apartments ||--o{ apartment_residents : houses
    users ||--o{ apartment_residents : resident_profile
    apartments ||--o{ apartment_invitations : issues

    apartments ||--o{ water_tanks : owns
    water_tanks ||--o{ water_level_readings : logs
    apartments ||--o{ water_consumption_records : tracks
    apartments ||--o{ water_predictions : forecasts

    users ||--o| tanker_suppliers : operates
    tanker_suppliers ||--o{ tankers : owns
    tanker_suppliers ||--o{ drivers : employs
    users ||--o| drivers : driver_account

    apartments ||--o{ tanker_bookings : places
    tanker_suppliers ||--o{ tanker_bookings : fulfills
    tankers ||--o{ tanker_bookings : assigned_to
    drivers ||--o{ tanker_bookings : delivers
    tanker_bookings ||--o{ booking_status_history : audits
    tanker_bookings ||--o| delivery_verifications : verifies_otp
    tanker_bookings ||--o| feedback : rated_by

    apartments ||--o{ shared_orders : initiates
    tanker_suppliers ||--o{ shared_orders : fulfills
    tankers ||--o{ shared_orders : assigned_tanker
    shared_orders ||--o{ shared_order_participants : includes
    apartments ||--o{ shared_order_participants : joins
    shared_orders ||--o{ shared_order_deliveries : tracks

    apartments ||--o{ expenses : incurs
    tanker_bookings ||--o{ expenses : generates
    apartments ||--o{ payments : pays
    tanker_bookings ||--o{ payments : settles
    expenses ||--o| payments : linked_payment

    apartments ||--o{ complaints : receives
    users ||--o{ complaints : submits
```

## Core Table Groups
- **Identity & Auth**: `users`, `roles`, `user_roles`, `refresh_tokens`, `password_reset_tokens`, `audit_logs`
- **Apartments & Water**: `apartments`, `apartment_blocks`, `apartment_residents`, `apartment_invitations`, `water_tanks`, `water_level_readings`, `water_consumption_records`, `water_predictions`
- **Supply & Fulfillment**: `tanker_suppliers`, `tankers`, `drivers`, `tanker_bookings`, `booking_status_history`, `delivery_verifications`, `feedback`
- **Shared Orders**: `shared_orders`, `shared_order_participants`, `shared_order_deliveries`
- **Finance & Engagement**: `expenses`, `payments`, `notifications`, `complaints`, `announcements`, `system_settings`
