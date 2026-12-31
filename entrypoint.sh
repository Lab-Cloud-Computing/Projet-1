#!/bin/sh

set -eu

CLASSPATH="/app/classes:/app/dependency/*"

LOCAL_IP="$(hostname -i | awk '{print $1}')"

ROLE="${1:-main}"

start_container() {

    exec java -cp "$CLASSPATH" jade.Boot \
        -container \
        -host jade-main \
        -port 1099 \
        -local-host "$LOCAL_IP" \
        "$@"
}

case "$ROLE" in

    main)

        exec java -cp "$CLASSPATH" jade.Boot \
            -name campus-platform \
            -host "$LOCAL_IP" \
            -local-host "$LOCAL_IP" \
            -port 1099

        ;;

    primary)

        start_container \
            -agents "resource:com.campus.agents.ResourceAgent"

        ;;

    backup)

        start_container \
            -agents "backup:com.campus.agents.BackupAgent"

        ;;

    coordinator)

        start_container \
            -agents "coordinator1:com.campus.agents.CoordinatorAgent(1);coordinator2:com.campus.agents.CoordinatorAgent(2);coordinator3:com.campus.agents.CoordinatorAgent(3)"

        ;;

    student)

        DESTINATION="${2:-resource}"

        start_container \
            -agents "student-$(hostname):com.campus.agents.StudentAgent(0,$DESTINATION)"

        ;;

    resource-worker)

        AGENT_NAME="resource-$(hostname)"

        start_container \
            -agents "$AGENT_NAME:com.campus.agents.ResourceAgent"

        ;;

    *)

        echo "Role inconnu : $ROLE"
        exit 1

        ;;

esac