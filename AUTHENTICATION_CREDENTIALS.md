# Authentication Credentials

## Updated User Accounts

All usernames are automatically converted to lowercase during login. Use the credentials below to access the system.

### System Admin
- **Username:** `admin`
- **Password:** `admin123`
- **Role:** System Admin (Full Access)

### Community Health Workers (CHW)

1. **CHW - Ruth Gwiza**
   - **Username:** `chwruth`
   - **Password:** `chw123`
   - **Role:** CHW

2. **CHW - Nziza Benjamin**
   - **Username:** `chwnziza`
   - **Password:** `chw123`
   - **Role:** CHW

3. **CHW - Test User**
   - **Username:** `chwtest`
   - **Password:** `chw123`
   - **Role:** CHW

### Health Officers

1. **Health Officer**
   - **Username:** `healthofficer`
   - **Password:** `health123`
   - **Role:** Health Officer

2. **Health Officer - Supervisor**
   - **Username:** `supervisor`
   - **Password:** `super123`
   - **Role:** Health Officer

### Parents/Guardians

All parents use the same password for easy testing: `parent123`

1. **Parent - Ruth Gwiza**
   - **Username:** `ruthgwiza`
   - **Password:** `parent123`

2. **Parent - Nziza Benjamin**
   - **Username:** `nzizabenjamin`
   - **Password:** `parent123`

3. **Parent - Cyubahiro Eddy**
   - **Username:** `cyubahiro`
   - **Password:** `parent123`

4. **Parent - Baraka Johnson**
   - **Username:** `barakajohnson`
   - **Password:** `parent123`

5. **Parent - Tonkuba Decon**
   - **Username:** `tonkubadecon`
   - **Password:** `parent123`

6. **Parent - Manira Theoneste**
   - **Username:** `maniratheoneste`
   - **Password:** `parent123`

7. **Parent - Kidda Vinah**
   - **Username:** `kiddavinah`
   - **Password:** `parent123`

8. **Parent - Munezero Eugene**
   - **Username:** `munezeroeugene`
   - **Password:** `parent123`

9. **Parent - Serge Dukuziyaremye**
   - **Username:** `sergedukuziyaremye`
   - **Password:** `parent123`

10. **Parent - Ineza**
    - **Username:** `ineza74`
    - **Password:** `parent123`

### Test Accounts

1. **Test CHW**
   - **Username:** `testchw`
   - **Password:** `test123`
   - **Role:** CHW

2. **Test Parent**
   - **Username:** `testparent`
   - **Password:** `test123`
   - **Role:** Parent/Guardian

## Quick Login Guide

### For Testing CHW Features:
- Username: `chwruth` or `chwtest`
- Password: `chw123`
- Select Role: **CHW**

### For Testing Parent Features:
- Username: `testparent` or `ruthgwiza`
- Password: `test123` or `parent123`
- Select Role: **Parent/Guardian**

### For Testing Admin Features:
- Username: `admin`
- Password: `admin123`
- Select Role: **CHW** (Admin has all permissions)

### For Testing Health Officer Features:
- Username: `healthofficer` or `supervisor`
- Password: `health123` or `super123`
- Select Role: **CHW** (Health Officer role will be recognized)

## Important Notes

1. **Username Normalization:** All usernames are automatically converted to lowercase when logging in. You can type them in any case.

2. **Password:** Passwords are case-sensitive and stored as-is.

3. **Role Selection:** Make sure to select the correct role (CHW or Parent/Guardian) in the login screen toggle buttons.

4. **First Launch:** On first app launch, all default users are automatically created in the database.

5. **Database Reset:** If you need to reset users, uninstall and reinstall the app, or clear app data.

## Troubleshooting

If login fails:
1. Ensure you've selected the correct role (CHW or Parent/Guardian)
2. Check that username and password match exactly (case-sensitive for passwords)
3. Wait a few seconds after app launch for users to be seeded
4. Check Logcat for "AuthManager" logs to see if users were seeded successfully



