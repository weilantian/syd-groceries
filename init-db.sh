#!/bin/bash
set -e
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" <<-EOSQL
    CREATE DATABASE bank;
    CREATE DATABASE deliveryco;
    CREATE DATABASE email;
EOSQL