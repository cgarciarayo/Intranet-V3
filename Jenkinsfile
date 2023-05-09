
/*****************      README      **************************

 Considerations to be considered:

  - function 'setEnvironmentVariables' defines variables that changes for each environment. Options available in that
    function is coupled with pipeline parameter DEPLOY_ENVIRONMENT

 If you reuse this file for a different project you will have to update variables like
 SRC_URL_PROJECT, and IMAGE_TAG_NAME

TODO: Completar los entornos(info)
 + DEPLOY_ENVIRONMENT: mandatory - environment where artefact must be deployed. Options available:
 DEV 
 PRE    --> 10.0.16.5
 PRO    --> 

 *************************************************************/

/**
 * Function to allow to check required environment variables
 **/
def checkValueIsNotEmpty(variable){
    def value = sh(script: 'echo $'+ variable, returnStdout: true)
    echo "value is " + value
    if (value == null || value.trim() == ""){
        error("Stopping - variable " + variable + " must be defined into pipeline")
    }
}

/**
 * Define constants
 */
def SRC_URL_PROJECT = "gitlab.futurespace.es/4011-INTRANET/intranetv3.git"

/* image tab name must have the prefix with unit number, and project id */
def IMAGE_TAG_NAME="bu00/p4011/intranet-v3"

/**
 * setting environment variables
 * It is used a function to been able to do it dynamically depending on pipeline parameters
 **/
def setEnvironmentVariables()
{
    // default docker registry
    env.REGISTRY_HOST = "futurespace.azurecr.io"
    env.REGISTRY_CREDENTIAL_PUSH = 'default_docker_registry_credentials'
    env.REGISTRY_CREDENTIAL_PULL = 'docker_registry_only_pull'
    // TODO - now - use specific jenkins user for this project
    env.GITLAB_CREDENTIALS = 'jenkins_4011'
    // default branch - master
    if (env.SRC_BRANCH == null){
        env.SRC_BRANCH="origin/master"
    }

    setEnvironmentVariablesForEnvironment(env.DEPLOY_ENVIRONMENT)

}

/**
 * define variables depending environment selected
 **/
def setEnvironmentVariablesForEnvironment(environment)
{
/*TODO: Repasar Ips, Revisa SSH_Credenciales*/
    if (environment == "dev") {
        env.DEPLOY_SERVER_IP="192.168.9.89"
        // ssh connect sshPublisher plugin
        env.DEPLOY_SERVER_CREDENTIALS_ID="ssh_"
        env.DEPLOY_SERVER_ALIAS="dev"
        env.DEPLOY_TARGET_DIR_PATH="/data/intranetv3"
    }
    else if (environment == "pre") {
        env.DEPLOY_SERVER_IP="10.0.16.5"
        // ssh connect sshPublisher plugin
        env.DEPLOY_SERVER_CREDENTIALS_ID="ssh_f004011az-f-s01"
        env.DEPLOY_SERVER_ALIAS="pre"
        env.SICARIUS_FOLDER="intranetv3"
        env.DEPLOY_TARGET_DIR_PATH="/data/intranetv3"
    }
    else if (environment == "pro") {
        env.DEPLOY_SERVER_IP="10.0.16.4"
        // ssh connect sshPublisher plugin
        env.DEPLOY_SERVER_CREDENTIALS_ID="ssh_f004011az-f-p01"
        env.DEPLOY_SERVER_ALIAS="pro"
        env.SICARIUS_FOLDER="intranetv3"
        env.DEPLOY_TARGET_DIR_PATH="/data/intranetv3"
    }
    else {
        error("Stopping - environment " + environment + " not allowed")
    }
}

/**
 * remote server where to deploy artefacts
 **/
def setRemoteServer(alias, credentialsId, host){
    script {
        withCredentials([usernamePassword(credentialsId: credentialsId, passwordVariable: 'pwd', usernameVariable: 'user')]) {
            REMOTE_SERVER = [name: alias, host: host, user: user, password: pwd, allowAnyHosts: true]
        }
    }
}

/**
 *  Pipeline definition using declarative syntax
 **/
pipeline {
    agent any
    parameters {
        choice(
                choices: ['dev', 'pre', 'pro'],
                description: 'Environment where artefact must be deployed to.',
                name: 'DEPLOY_ENVIRONMENT')
        gitParameter (
                branchFilter: 'origin/(.*)',
                defaultValue: 'CONFIG_DOCKER',
                type: 'PT_BRANCH',
                useRepository: "https://${SRC_URL_PROJECT}",
                name: 'SRC_BRANCH',
                description: 'Branch to deploy')
        booleanParam(
                defaultValue: true,
                description: 'To allow to execute the pipeline without publish the artefacts (environment will not been changed)',
                name: 'PUBLISH_ARTEFACT')
    }
    environment {
        dockerImage = ''
    }
    stages {
        stage('Initialize'){
            steps{
                cleanWs()
                setEnvironmentVariables()
                echo "Branch is SRC_BRANCH=${SRC_BRANCH}"
                echo "Deploy server name is DEPLOY_SERVER_CREDENTIALS_ID=${DEPLOY_SERVER_CREDENTIALS_ID}"
                script{
                    // set build description with selected options
                    def description = "${SRC_BRANCH} - ${DEPLOY_SERVER_ALIAS}"
                    if (env.PUBLISH_ARTEFACT != "true"){
                        description += " - No Publish"
                    }
                    currentBuild.description = description
                }
            }
        }
        stage('Check Versions') {
            parallel {
                stage('Path') {
                    steps {
                        sh 'echo PATH is equal to $PATH'
                    }
                }
                stage('Java') {
                    steps {
                        // sh 'find / -name "java"'
                        sh 'echo JAVA_HOME is ${JAVA_HOME}'
                        sh 'java -version'
                    }
                }
                stage('Docker'){
                    steps{
                        sh 'docker --version'
                    }
                }
                stage('Git') {
                    steps {
                        sh 'git --version'
                    }
                }
                stage('Maven') {
                    steps {
                        script {
                            env.MVN_HOME = "${tool 'Maven 3.8.5'}"
                            env.PATH="${MVN_HOME}/bin:${env.PATH}"
                            sh 'mvn --version'
                        }
                    }
                }
                stage('Node') {
                    steps {
                        script {
                            env.NODEJS_HOME = "${tool 'node 11.5.0'}"
                            env.PATH="${env.NODEJS_HOME}/bin:${env.PATH}"
                            sh 'npm --version'
                        }
                    }
                }
            }
        }
        stage('Download source code'){
            steps{
                // download project source code (needed retry due to certificate problems on gitlab)
                retry(5) {
                    git credentialsId: "${GITLAB_CREDENTIALS}", url: "https://${SRC_URL_PROJECT}"
                }
                //sh("git clone https://${username}:${password}@${SRC_URL_PROJECT} .")
                retry(5) {
                    sh("git checkout -b project origin/${SRC_BRANCH}")
                }
                script {
                    env.GIT_COMMIT_ID = sh(script: 'git rev-parse --short HEAD', returnStdout: true).trim()
                }
                echo "git commit ${GIT_COMMIT_ID}"
            }
        }
        stage('Docker - build'){
            steps {
                withCredentials([usernamePassword(credentialsId: 'nexus_only_read', passwordVariable: 'password', usernameVariable: 'username')]) {
                    // need credentials to use as arg variables to deploy docker
                    script {
                        // variable needed to allow copy out target folder as a result of package into docker build
                        env.DOCKER_BUILDKIT='1'
                        env.ARG_NEXUS_USERNAME="${username}"
                        env.ARG_NEXUS_PWD="${password}"
                        // build image again to extract target and artefacts - it is needed to execute it twice, but thanks to cache mechanism in docker, second time is very fast
                        docker.build("${IMAGE_TAG_NAME}:${BUILD_NUMBER}", ". -o out --target export")
                        dockerImage = docker.build("${IMAGE_TAG_NAME}:${BUILD_NUMBER}", "--build-arg ARG_GIT_COMMIT=${GIT_COMMIT_ID} --build-arg ARG_GIT_BRANCH=${SRC_BRANCH} --build-arg ARG_NEXUS_USERNAME --build-arg ARG_NEXUS_PWD .")
                    }
                }
                archiveArtifacts artifacts: "out/artifacts/*.war", fingerprint: true
            }
        }
        stage('SonarQube analysis') {
            steps {
                // moving out files from build to been able to make sonar scan
                sh 'mv ./out/target ./target';
                // credentials to been able to use settings and download dependencies from Nexus (future)
                withCredentials([usernamePassword(credentialsId: 'nexus_only_read', passwordVariable: 'password', usernameVariable: 'username')]) {
                    // need credentials to use as arg variables to deploy docker
                    script {
                        env.NEXUS_USERNAME="${username}"
                        env.NEXUS_PWD="${password}"

                        // Sonar scan
                        withSonarQubeEnv(installationName: 'sonar.futurespace.es') {
                            sh 'mvn sonar:sonar --settings deploy/mvn_settings.xml'
                        }
                    }
                }
            }
        }
         stage("Sonar Quality Gate") {
             steps {
                 retry (5){
                     timeout(time: 5, unit: 'SECONDS') {
                         // Parameter indicates whether to set pipeline to UNSTABLE if Quality Gate fails
                         // true = set pipeline to UNSTABLE, false = don't
                         waitForQualityGate abortPipeline: true
                     }
                 }
             }
         }
        stage('Push image'){
            steps {
                script {
                    docker.withRegistry( 'http://'+env.REGISTRY_HOST, env.REGISTRY_CREDENTIAL_PUSH ) {
                        dockerImage.push("${DEPLOY_SERVER_ALIAS}")
                    }
                }
            }
        }
        stage('Deploy config files'){
            when {
                expression {
                    return env.PUBLISH_ARTEFACT == "true"
                }
            }
            steps {
                // extracting as artefact .env and docker-compose files
                archiveArtifacts artifacts: "deploy/docker-compose.yml", fingerprint: true
                archiveArtifacts artifacts: "deploy/${DEPLOY_SERVER_ALIAS}/.env", fingerprint: true

                // create folder target if not exists
                sshCommand remote: REMOTE_SERVER, command: "mkdir -p ${DEPLOY_TARGET_DIR_PATH}"
                // copy docker compose files to destination target
                sshPut remote: REMOTE_SERVER, from: "deploy/docker-compose.yml", into: "${DEPLOY_TARGET_DIR_PATH}/docker-compose.yml"
                sshPut remote: REMOTE_SERVER, from: "deploy/${DEPLOY_SERVER_ALIAS}/.env", into: "${DEPLOY_TARGET_DIR_PATH}/.env"
                // ensure sessions.sqlite and  exists to avoid problems when docker-compose will do the binding

                // crete folder for logs
                sshCommand remote: REMOTE_SERVER, command: "mkdir -p ${DEPLOY_TARGET_DIR_PATH}/logs"
                sshCommand remote: REMOTE_SERVER, command: "sudo chown -R 1000:1000 ${DEPLOY_TARGET_DIR_PATH}/logs"

            }
        }
        stage('Update image'){
            when {
                expression {
                    return env.PUBLISH_ARTEFACT == "true"
                }
            }
            steps {
                setRemoteServer(env.DEPLOY_SERVER_ALIAS, env.DEPLOY_SERVER_CREDENTIALS_ID, env.DEPLOY_SERVER_IP)
                // login into docker repository into REMOTE host to allow to deploy
                withCredentials([usernamePassword(credentialsId: env.REGISTRY_CREDENTIAL_PULL, passwordVariable: 'password', usernameVariable: 'username')]) {
                    script {
                        sshCommand remote: REMOTE_SERVER, command: "docker login ${REGISTRY_HOST} -u ${username} -p ${password}"
                    }
                }
                // be sure you already have deployed configuration (crawler-deploy) and docker-compose.yml and .env files are in the DEPLOY_TARGET_DIR_PATH
                // updating images into docker-compose stack with name sicarius3 (or creating if no exists)
                sshCommand remote: REMOTE_SERVER, command: "docker-compose -f ${DEPLOY_TARGET_DIR_PATH}/docker-compose.yml pull"
                sshCommand remote: REMOTE_SERVER, command: "docker-compose -f --env-file ./${DEPLOY_ENVIRONMENT}/.env ${DEPLOY_TARGET_DIR_PATH}/docker-compose.yml up -d --remove-orphans"
                // logout into docker repository to avoid security problems - password stored unencrypted by docker
                sshCommand remote: REMOTE_SERVER, command: "docker logout ${REGISTRY_HOST}"
            }
        }
    }
}
