#!/usr/bin/env bash
# =========================================================================
# Oracle 23ai Data Pump Schema Backup Script (expdp)
# School Management System (SMS)
# =========================================================================

set -euo pipefail

BACKUP_DIR="${BACKUP_DIR:-/opt/oracle/oradata/backups}"
TIMESTAMP=$(date +"%Y%m%d_%H%M%S")
DUMPFILE="sms_backup_${TIMESTAMP}.dmp"
LOGFILE="sms_backup_${TIMESTAMP}.log"
SCHEMA="${DB_USERNAME:-SMS_USER}"
PASSWORD="${DB_PASSWORD:-sms123}"
SERVICE="${DB_SERVICE:-FREEPDB1}"
CONTAINER_NAME="${CONTAINER_NAME:-sms-oracle-db}"

echo "========================================================================="
echo " Starting Oracle Data Pump Backup for Schema: ${SCHEMA}"
echo " Timestamp: ${TIMESTAMP}"
echo " Target File: ${DUMPFILE}"
echo "========================================================================="

# Determine if running directly inside container or from host via docker exec
if [ -f "/.dockerenv" ] || command -v expdp >/dev/null 2>&1; then
    mkdir -p "${BACKUP_DIR}"
    
    # Run expdp directly
    expdp "${SCHEMA}/${PASSWORD}@//localhost:1521/${SERVICE}" \
        schemas="${SCHEMA}" \
        directory=DATA_PUMP_DIR \
        dumpfile="${DUMPFILE}" \
        logfile="${LOGFILE}" \
        compression=ALL \
        reuse_dumpfiles=YES

    echo " Backup completed successfully: ${DUMPFILE}"
else
    # Execute through Docker container
    echo "Running backup via Docker container: ${CONTAINER_NAME}..."
    docker exec -i "${CONTAINER_NAME}" bash -c "
        expdp ${SCHEMA}/${PASSWORD}@//localhost:1521/${SERVICE} \
            schemas=${SCHEMA} \
            directory=DATA_PUMP_DIR \
            dumpfile=${DUMPFILE} \
            logfile=${LOGFILE} \
            compression=ALL \
            reuse_dumpfiles=YES
    "
    echo " Copying backup from container to local host directory ./backups..."
    mkdir -p ./backups
    docker cp "${CONTAINER_NAME}:/opt/oracle/admin/FREE/dpdump/${DUMPFILE}" "./backups/${DUMPFILE}"
    docker cp "${CONTAINER_NAME}:/opt/oracle/admin/FREE/dpdump/${LOGFILE}" "./backups/${LOGFILE}"
    echo " Backup saved to ./backups/${DUMPFILE}"
fi

echo "========================================================================="
echo " Backup process finished successfully."
echo "========================================================================="
