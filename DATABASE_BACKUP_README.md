# Database Backup & Restore System

This system provides comprehensive backup and restore functionality for the MySQL database in the BookStore application.

## Features

- **Manual Backup**: Create on-demand database backups via REST API
- **Scheduled Backup**: Automatic daily backups at 2 AM
- **Backup Management**: List, view, and delete backup files
- **Database Restore**: Restore database from backup files
- **Automatic Cleanup**: Remove old backups based on retention policy
- **Flexible Options**: Choose to backup schema only, data only, or both

## Configuration

Add these properties to your `application.properties`:

```properties
# Database Backup Configuration
backup.directory=./backups
backup.mysqldump.path=mysqldump
backup.mysql.path=mysql
backup.retention.days=30
backup.scheduled.enabled=true
spring.task.scheduling.enabled=true
```

## API Endpoints

All endpoints require ADMIN role and are prefixed with `/v1/api/admin/database`

### Create Backup

**POST** `/v1/api/admin/database/backup`

```json
{
  "backupName": "production_backup_20241202",
  "description": "Production backup before deployment",
  "includeData": true,
  "includeSchema": true,
  "tables": ["users", "products"] // Optional: specific tables only
}
```

### Quick Backup

**POST** `/v1/api/admin/database/backup/quick`

Creates a quick backup with default settings.

### List Backups

**GET** `/v1/api/admin/database/backups`

Returns list of all backup files with metadata.

### Restore Database

**POST** `/v1/api/admin/database/restore`

```json
{
  "backupFileName": "production_backup_20241202_143022.sql",
  "dropExistingTables": false,
  "createDatabase": false
}
```

### Delete Backup

**DELETE** `/v1/api/admin/database/backup/{fileName}`

### Cleanup Old Backups

**POST** `/v1/api/admin/database/cleanup`

## Scheduled Operations

- **Daily Backup**: Runs at 2:00 AM every day
- **Weekly Cleanup**: Runs at 3:00 AM every Sunday
- **Startup Backup**: Creates backup 1 minute after application starts

## Usage Examples

### 1. Create a Full Backup

```bash
curl -X POST "http://localhost:8080/v1/api/admin/database/backup" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "backupName": "full_backup",
    "description": "Complete database backup",
    "includeData": true,
    "includeSchema": true
  }'
```

### 2. Schema-Only Backup

```bash
curl -X POST "http://localhost:8080/v1/api/admin/database/backup" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "backupName": "schema_backup",
    "description": "Database schema only",
    "includeData": false,
    "includeSchema": true
  }'
```

### 3. List All Backups

```bash
curl -X GET "http://localhost:8080/v1/api/admin/database/backups" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 4. Restore from Backup

```bash
curl -X POST "http://localhost:8080/v1/api/admin/database/restore" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "backupFileName": "full_backup_20241202_143022.sql",
    "dropExistingTables": false
  }'
```

### 5. Delete Old Backup

```bash
curl -X DELETE "http://localhost:8080/v1/api/admin/database/backup/old_backup_20241101_120000.sql" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Response Format

All responses follow the standard `BaseRespone` format:

```json
{
  "statusCode": 200,
  "message": "Backup created successfully",
  "data": {
    "backupId": "uuid-string",
    "backupName": "production_backup",
    "fileName": "production_backup_20241202_143022.sql",
    "createdAt": "2024-12-02T14:30:22",
    "status": "SUCCESS",
    "fileSizeBytes": 1024000,
    "includeData": true,
    "includeSchema": true
  }
}
```

## Security Considerations

- All endpoints require ADMIN role authentication
- Backup files are stored locally on the server
- Consider implementing additional access controls for production
- Backup files contain sensitive data - ensure proper file system permissions

## Prerequisites

- MySQL client tools (`mysqldump` and `mysql`) must be installed and available in system PATH
- Sufficient disk space for backup files
- Proper database connection permissions

## Troubleshooting

### Common Issues

1. **MySQL tools not found**: Ensure `mysqldump` and `mysql` are in system PATH
2. **Permission denied**: Check file system permissions for backup directory
3. **Backup timeout**: Large databases may need increased timeout values
4. **Memory issues**: For very large databases, consider streaming backups

### Configuration Adjustments

```properties
# For Windows with MySQL installed in custom location
backup.mysqldump.path=C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysqldump.exe
backup.mysql.path=C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysql.exe

# Custom backup directory
backup.directory=D:\\backups

# Longer retention period
backup.retention.days=90

# Disable scheduled backups
backup.scheduled.enabled=false
```

## File Structure

Backup files are organized as:
```
./backups/
├── daily_backup_2024-12-01_02-00-00.sql
├── daily_backup_2024-12-02_02-00-00.sql
├── production_backup_20241202_143022.sql
└── quick_backup_20241202_151030.sql
```

## Monitoring

Check application logs for backup operations:
- Successful backups are logged at INFO level
- Failed operations are logged at ERROR level
- Scheduled operations include detailed timing information