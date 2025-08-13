pipeline {
    agent any

    parameters {
        // Define runtime parameters for the pipeline
        string(name: 'API_VERSION', defaultValue: 'v1', description: 'API version to use for tests')
        string(name: 'ENVIRONMENT', defaultValue: 'dev', description: 'Environment for test execution (dev, test, prod, etc.)')
        string(name: 'LOG_LEVEL', defaultValue: 'DEBUG', description: 'Log level for test execution')
    }

    environment {
        // Set runtime environment variables using parameters
        BASE_URL = ''
        API_VERSION = params.API_VERSION
        LOG_LEVEL = params.LOG_LEVEL
    }

    stages {
        stage('Checkout') {
            steps {
                // Checkout the code from the repository
                git 'https://github.com/your-repo/test-repo.git'
            }
        }

        stage('Install Dependencies') {
            steps {
                // Install Maven dependencies (or Gradle if using Gradle)
                sh 'mvn clean install'
            }
        }

        stage('Set Up Environment') {
            steps {
                script {
                    // Set the BASE_URL dynamically based on the environment parameter
                    if (params.ENVIRONMENT == 'dev') {
                        env.BASE_URL = 'https://dev.nopcommerce.com'
                    } else if (params.ENVIRONMENT == 'test') {
                        env.BASE_URL = 'https://test.nopcommerce.com'
                    } else if (params.ENVIRONMENT == 'prod') {
                        env.BASE_URL = 'https://prod.nopcommerce.com'
                    } else if (params.ENVIRONMENT == 'stag') {
                        env.BASE_URL = 'https://stag.nopcommerce.com'
                    } else {
                        error "Invalid environment parameter value: ${params.ENVIRONMENT}"
                    }

                    echo "Test environment set to: ${env.BASE_URL}"
                }
            }
        }

        stage('Run Tests in Parallel') {
            parallel {
                stage('Run API Tests') {
                    steps {
                        script {
                            echo "Running API tests with parameters: API_VERSION=${env.API_VERSION}, ENVIRONMENT=${env.BASE_URL}, LOG_LEVEL=${env.LOG_LEVEL}"

                            // Run API tests using Maven (pass parameters as system properties)
                            sh """
                                mvn test -DapiVersion=${env.API_VERSION} \
                                         -Denvironment=${env.BASE_URL} \
                                         -DlogLevel=${env.LOG_LEVEL}
                            """
                        }
                    }
                }

                stage('Run UI Tests') {
                    steps {
                        script {
                            echo "Running UI tests with parameters: API_VERSION=${env.API_VERSION}, ENVIRONMENT=${env.BASE_URL}, LOG_LEVEL=${env.LOG_LEVEL}"

                            // Run UI tests (assuming Maven or a suitable command for UI tests)
                            sh """
                                mvn test -DapiVersion=${env.API_VERSION} \
                                         -Denvironment=${env.BASE_URL} \
                                         -DlogLevel=${env.LOG_LEVEL}
                            """
                        }
                    }
                }

                // You can add more parallel stages for different test suites (e.g., integration, performance)
                stage('Run Integration Tests') {
                    steps {
                        script {
                            echo "Running Integration tests with parameters: API_VERSION=${env.API_VERSION}, ENVIRONMENT=${env.BASE_URL}, LOG_LEVEL=${env.LOG_LEVEL}"

                            // Run integration tests
                            sh """
                                mvn test -DapiVersion=${env.API_VERSION} \
                                         -Denvironment=${env.BASE_URL} \
                                         -DlogLevel=${env.LOG_LEVEL}
                            """
                        }
                    }
                }
            }
        }

        stage('Post-Test Cleanup') {
            steps {
                // Cleanup after the tests
                echo "Cleaning up after test execution"
            }
        }
    }

    post {
        always {
            echo "Cleaning workspace and performing any necessary post-execution actions."
        }

        success {
            echo "Tests executed successfully."
        }

        failure {
            echo "Test execution failed."
        }
    }
}
