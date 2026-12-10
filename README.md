# Student Result Management System — Jenkins CI/CD Project

This project is divided into three independent practical parts:

1. **Part 1 — Jenkins + Java + Maven + JUnit** (no Docker or SonarQube required)
2. **Part 2 — Jenkins + SonarQube** (configure and run on the college system)
3. **Part 3 — Jenkins + Docker Hub** (configure and run on the college system)

The application is a small Java console program that calculates a student's total, percentage, result and grade. The code is intentionally simple so it is easy to explain in a lab exam or viva.

## Project requirements

- Java JDK 21
- Apache Maven 3.9+ (or a compatible Maven 3.x release)
- Jenkins with Pipeline and Git plugins
- A GitHub repository containing this project

For Part 1, you only need Java, Maven, Jenkins and Git. **You do not need Docker Desktop, a Docker Hub account or SonarQube on your laptop.**

## Folder structure

```text
Student-Result-Management-Jenkins/
├── src/
│   ├── main/java/com/example/result/StudentResult.java
│   └── test/java/com/example/result/StudentResultTest.java
├── Jenkinsfile                 # Part 1 pipeline
├── Jenkinsfile.part2           # Part 2 pipeline (SonarQube)
├── Jenkinsfile.part3           # Part 3 pipeline (Docker Hub)
├── pom.xml
├── sonar-project.properties
├── Dockerfile
└── README.md
```

---

# PART 1 — Jenkins CI Pipeline

## A. Check Java and Maven

Open Command Prompt or PowerShell:

```bat
java -version
mvn -version
git --version
```

Java should report version 21. Maven should report a Maven 3.x version.

## B. Extract and test the project

1. Extract the ZIP.
2. Open the extracted `Student-Result-Management-Jenkins` folder in VS Code.
3. Open Terminal → New Terminal.
4. Run:

```bat
mvn clean test
```

Then run:

```bat
mvn clean package
```

The tests should pass and the JAR should be created in `target`.

## C. Upload the project to GitHub

Create an empty GitHub repository, for example `Student-Result-Management-Jenkins`.

Run these commands from the project folder (replace the URL with your own repository URL):

```bat
git init
git add .
git commit -m "Initial Student Result Management project"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/Student-Result-Management-Jenkins.git
git push -u origin main
```

If Git says that `origin` already exists, use:

```bat
git remote set-url origin https://github.com/YOUR-USERNAME/Student-Result-Management-Jenkins.git
git push -u origin main
```

## D. Configure tools in Jenkins

1. Open Jenkins (for example `http://localhost:8080`).
2. Go to **Manage Jenkins → Tools** (older Jenkins versions may show **Global Tool Configuration**).
3. Under **JDK installations**, add a JDK installation with the exact name:

   `jdk21`

   Set JAVA_HOME to your installed JDK 21 folder. If Jenkins offers automatic installation, that is another option.

4. Under **Maven installations**, add a Maven installation with the exact name:

   `maven`

   Select automatic installation or enter the Maven home directory.
5. Save.

**Important:** The names in Jenkins must match the names in the Jenkinsfile exactly. If your configured names are different, edit the `tools` section of the Jenkinsfile. Do not put `JDK 25` in the Jenkinsfile unless that exact installation is configured in Jenkins.

## E. Create the Jenkins Pipeline job

1. From the Jenkins dashboard, click **New Item**.
2. Enter `Student-Result-Part1`.
3. Select **Pipeline**, then click **OK**.
4. Scroll to **Pipeline**.
5. Set **Definition** to `Pipeline script from SCM`.
6. Set **SCM** to `Git`.
7. Paste your GitHub repository URL.
8. Set **Branch Specifier** to `*/main`.
9. Set **Script Path** to `Jenkinsfile`.
10. Click **Save**.
11. Click **Build Now**.
12. Open the build number → **Pipeline Overview / Stages** and confirm that checkout, compile, test and package stages are green.

Part 1 stages:
- SCM Checkout
- Maven Version
- Clean and Compile
- Unit Tests
- Package JAR
- Archive Artifact

If a stage fails, open that stage's Console Output and read the first actual error. Common causes are incorrect JDK/Maven tool names, wrong Git URL, or Java not configured on the Jenkins agent.

---

# PART 2 — Jenkins + SonarQube (do this at college)

Part 2 uses the same Java project, but adds static code analysis with SonarQube. You do not need to configure this on your laptop now.

## A. College system prerequisites

Ask the lab administrator/teacher whether the college system has:
- Jenkins running and accessible
- SonarQube Server running and accessible from Jenkins
- Java 21 and Maven configured in Jenkins
- Permission to install Jenkins plugins and create SonarQube tokens

If SonarQube is not installed or you do not have permission, ask the lab administrator. Do not assume `localhost:9000` is correct: use the actual SonarQube URL provided by the college.

## B. Install/configure the Jenkins plugin

1. Jenkins → **Manage Jenkins → Plugins**.
2. Install **SonarQube Scanner** (also called SonarQube Scanner for Jenkins).
3. Restart Jenkins if requested.
4. Go to **Manage Jenkins → Credentials** and add a **Secret text** credential containing your SonarQube token. Use ID:

   `sonarqube-token`

5. Go to **Manage Jenkins → System**.
6. Find **SonarQube servers** and add a server:
   - Name: `SonarQube`
   - Server URL: the college's actual SonarQube URL
   - Server authentication token: select `sonarqube-token`
7. Save.

## C. Configure the SonarQube project

1. Sign in to the college SonarQube server.
2. Create a project with key:

   `student-result-management`

3. Generate a user token if you have not already generated one.
4. Store it in Jenkins as the Secret text credential described above. Never commit the token to GitHub.

## D. Configure the webhook

In SonarQube, open **Administration → Configuration → Webhooks** (the exact menu can vary by version), add a webhook with this URL:

```text
http://YOUR-JENKINS-HOST:8080/sonarqube-webhook/
```

Replace the host and port with the address that SonarQube can reach. The trailing slash is required for the Jenkins `waitForQualityGate` step. If Jenkins and SonarQube are on separate machines, `localhost` usually points to the wrong machine.

## E. Run Part 2

1. Push the project to GitHub, including `pom.xml` and `sonar-project.properties`.
2. In the Jenkins job configuration, change **Script Path** from `Jenkinsfile` to `Jenkinsfile.part2`.
3. Save and click **Build Now**.

The pipeline runs Maven tests, submits analysis to SonarQube, and waits for the Quality Gate result. If your teacher asks you to use a file named exactly `Jenkinsfile`, rename/copy `Jenkinsfile.part2` to `Jenkinsfile` in a separate branch or commit.

If the Quality Gate stage waits and times out, check the webhook URL, SonarQube server connectivity, and the Jenkins SonarQube server name. A successful Maven build alone does not prove that SonarQube analysis completed.

---

# PART 3 — Jenkins + Docker Hub (do this at college)

## A. College system prerequisites

- Docker Desktop installed and running (or Docker Engine available to the Jenkins agent)
- `docker version` works on the machine/agent that runs the Jenkins job
- Jenkins can access the Docker daemon
- A Docker Hub account
- Jenkins Pipeline and Credentials Binding plugins

**Important:** Installing Docker Desktop on your own Windows account is not enough if Jenkins runs as a Windows service under another account. The Jenkins agent/service must be able to execute Docker commands and access the Docker daemon. Ask the lab administrator if the Jenkins service cannot access Docker.

## B. Prepare Docker Hub

1. Sign in to Docker Hub.
2. Create a repository named `student-result-management`.
3. In Jenkins, go to **Manage Jenkins → Credentials**.
4. Add **Username with password** credentials:
   - Username: your Docker Hub username
   - Password: a Docker Hub access token (recommended), not your normal account password
   - ID: `dockerhub-credentials`
5. Save.

## C. Run Part 3

1. Make sure `Dockerfile` is in the project root.
2. Push the latest project files to GitHub.
3. In Jenkins job configuration, set **Script Path** to `Jenkinsfile.part3`.
4. Save and click **Build Now**.
5. The pipeline checks out the code, runs tests, builds the Docker image, logs in securely, and pushes the image to Docker Hub.

The image name is:

```text
YOUR-DOCKERHUB-USERNAME/student-result-management:BUILD_NUMBER
```

The pipeline also pushes the `latest` tag.

To test the image on a machine with Docker:

```bat
docker pull YOUR-DOCKERHUB-USERNAME/student-result-management:latest
docker run --rm YOUR-DOCKERHUB-USERNAME/student-result-management:latest
```

Before running Part 3, edit `Jenkinsfile.part3` and replace `YOUR-DOCKERHUB-USERNAME` with your actual Docker Hub username.

---

## Application example

Run the application after building:

```bat
java -jar target/student-result-management-1.0.0.jar
```

Example input:
- Student name: Ananya
- Marks in three subjects: 85, 90, 78

The program displays total marks, percentage, grade and pass/fail result.

## What to explain in a viva

- **Maven:** Builds the Java project and manages dependencies.
- **JUnit:** Runs automated unit tests.
- **Jenkins:** Automates checkout, build, test and packaging.
- **SonarQube:** Checks source code quality and reports issues.
- **Docker:** Packages the application and its runtime into an image.
- **Docker Hub:** Stores and shares Docker images.
- **CI:** Automatically builds and tests code changes.
- **CD:** Automates delivery of a build or image.

## Important notes

- Part 1 does not require SonarQube or Docker.
- Part 2 requires a reachable SonarQube server and a configured webhook.
- Part 3 requires Docker available to the Jenkins agent and valid Docker Hub credentials.
- Never commit passwords, access tokens or private credentials to GitHub.
- Jenkins tool names, credential IDs, server names and Script Path values are case-sensitive in practical use.
