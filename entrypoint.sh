#!/bin/bash

eval "$(ssh-agent -s)"
if [ ! -d "/root/.ssh/" ]; then
    mkdir /root/.ssh
    cat /run/secrets/ssh_id_rsa >> /root/.ssh/id_rsa
    chmod 600 /root/.ssh/*
    ssh-keyscan gitlab.futurespace.es > /root/.ssh/known_hosts
    git clone git@gitlab.futurespace.es:4011-INTRANET/intranetv3.git .
    git checkout develop
fi

tail -f /dev/null
