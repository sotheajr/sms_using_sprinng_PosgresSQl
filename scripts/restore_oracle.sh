#!/usr/bin/env bash
# =========================================================================
# Oracle 23ai Data Pump Schema Restore Script (impdp)
# School Management System (SMS)
# =========================================================================

set -euo pipefail

if [ "$#" -lt 1 ]; then
    echo "Usage: $0 <path_to_dumpfile.dmp>"
    echo "Example: $0 ./backups/sms_backup_20261127_120000.dmp"
    exit 1
fi

DUMP_SRC="$1"
FILENAME=$(basename "${DUMP_SRC}")
LOGFILE="sms_restore_$(date +"%Y%m%d_%H%M%S").log"
SCHEMA="${DB_USERNAME:-SMS_USER}"
PASSWORD="${DB_PASSWORD:-sms123}"
SERVICE="${DB_SERVICE:-FREEPDB1}"
CONTAINER_NAME="${CONTAINER_NAME:-sms-oracle-db}"

echo "========================================================================="
echo " Starting Oracle Data Pump Restore"
echo " Source File: ${DUMP_SRC}"
echo " Target Schema: ${SCHEMA}"
echo " Service: ${SERVICE}"
echo "========================================================================="

if [ -f "/.dockerenv" ] || command -v impdp >/dev/null 2>&1; then
    # Run impdp directly
    impdp "${SCHEMA}/${PASSWORD}@//localhost:1521/${SERVICE}" \
        schemas="${SCHEMA}" \
        directory=DATA_PUMP_DIR \
        dumpfile="${FILENAME}" \
        logfile="${LOGFILE}" \
        table_exists_action=REPLACE

    echo " Restore completed directly."
else
    # Execute through Docker container
    echo "Copying dumpfile to Docker container: ${CONTAINER_NAME}..."
    docker cp "${DUMP_SRC}" "${CONTAINER_NAME}:/opt/oracle/admin/FREE/dpdump/${FILENAME}"

    echo "Running impdp inside container..."
    docker exec -i "${CONTAINER_NAME}" bash -c "
        impdp ${SCHEMA}/${PASSWORD}@//localhost:1521/${SERVICE} \
            schemas=${SCHEMA} \
            directory=DATA_PUMP_DIR \
            dumpfile=${FILENAME} \
            logfile=${LOGFILE} \
            table_exists_action=REPLACE
    "
    echo " Restore finished successfully inside ${CONTAINER_NAME}."
fi

echo "========================================================================="
echo " Schema restore process completed."
echo "========================================================================="
