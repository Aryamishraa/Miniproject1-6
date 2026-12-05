# CampusFlow

CampusFlow is a Jakarta Servlet/JSP course-registration application backed by MySQL.
It targets Java 21 and is intended for Apache Tomcat 10.1.

## Requirements

- JDK 21
- Maven 3.9+
- MySQL 8+
- Apache Tomcat 10.1

On a Mac with Homebrew, install any missing tools:

```zsh
brew install --cask temurin@21
brew install maven mysql tomcat@10
```

In the terminal you will use for the following steps:

```zsh
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"
java -version
mvn -version
export CATALINA_HOME="$(brew --prefix tomcat@10)/libexec"
```

If using the Tomcat 10.1 installation already downloaded on this Mac instead of the
Homebrew installation, set:

```zsh
export CATALINA_HOME="$HOME/Downloads/tomcat/apache-tomcat-10.1.50"
```

## Configure MySQL

Start MySQL, then create the database and sample courses from the project directory:

```zsh
brew services start mysql
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample_data.sql
```

Enter the MySQL root password when prompted. If root has no password, press Return.
The schema creates `student_course_db`. The application reads `DB_URL`, `DB_USER`,
and `DB_PASSWORD`; these defaults are for a local MySQL server:

```zsh
export DB_URL="jdbc:mysql://localhost:3306/student_course_db"
export DB_USER="root"
read -s "DB_PASSWORD?MySQL root password (Return if blank): "
printf '\n'
export DB_PASSWORD
```

Keep these variables in the same terminal when starting Tomcat. For a non-root MySQL
account, create a user with privileges on `student_course_db` and set `DB_USER` and
`DB_PASSWORD` accordingly. Do not commit credentials.

## Test the database connection

Compile the small check class and its runtime classpath, then run it. It reports the
selected database and checks for all three required tables without printing credentials:

```zsh
mvn test-compile dependency:build-classpath -Dmdep.outputFile=target/database-test-classpath.txt
java -cp "target/test-classes:target/classes:$(cat target/database-test-classpath.txt)" \
  com.college.util.DatabaseConnectionCheck
```

Run this before packaging. A failed check exits non-zero; verify MySQL is running,
then re-enter `DB_PASSWORD` in the same terminal and rerun it.

## Build and create an administrator

From the project directory:

```zsh
mvn clean package
CP="target/CampusFlow/WEB-INF/classes:target/CampusFlow/WEB-INF/lib/*"
read -s "ADMIN_PASSWORD?Choose an administrator password (at least 12 characters): "
printf '\n'
java -cp "$CP" com.college.util.InitAdmin \
  "Campus Administrator" admin@campusflow.local "$ADMIN_PASSWORD" "9999999999"
unset ADMIN_PASSWORD
```

The initializer stores a PBKDF2 hash. Run it once; it creates or updates the
`admin@campusflow.local` account. Choose a unique password and do not use a sample
password in a real deployment.

## Deploy and run

```zsh
cp target/CampusFlow.war "$CATALINA_HOME/webapps/"
"$CATALINA_HOME/bin/catalina.sh" run
```

Leave Tomcat running in this terminal and open
<http://localhost:8080/CampusFlow/>. If port 8080 is already in use, stop the
existing Tomcat instance before starting another one. This Mac's existing Tomcat
already hosts other demo applications; avoid stopping it unless you intend to stop
those applications as well. Press Ctrl-C to stop the foreground Tomcat process.

## Manual demonstration checks

1. Register a student with a unique email; sign out and log in with the new account.
   Try an incorrect password, then log in successfully.
2. Visit `/admin/dashboard` as a student; access must be denied. Sign out.
3. Sign in as the initialized administrator. Add a course with one seat, edit it,
   then verify the updated values in the course list. View Students, Registrations,
   and Reports.
4. Sign in as the student, filter courses by search term, duration, and availability;
   try each sort option. Register for the one-seat course and confirm it appears in
   My Courses. Submit the same registration again; it must not create another row.
5. To check the seat and registration records, run:

   ```zsh
   mysql -u root -p -D student_course_db -e \
     "SELECT id,name,total_seats,available_seats FROM courses; SELECT student_id,course_id,COUNT(*) AS registrations FROM registrations GROUP BY student_id,course_id;"
   ```

6. Sign out and revisit `/dashboard`; the request must return to the login page.

The registration path locks the course row, checks for an existing registration,
decrements a seat conditionally, inserts the registration, and commits or rolls back
inside one InnoDB transaction. For a manual last-seat check, have two student
sessions attempt to register for a course with one remaining seat; only one should
succeed. The schema's unique `(student_id, course_id)` key is a second duplicate
registration guard.

## Compatibility and verification

- Java compilation targets release 21; no Java 25-only APIs are used.
- Tomcat 10.1 supplies Servlet 6.0 and EL 5.0. The WAR packages JSTL 3.0 and MySQL
  Connector/J; container APIs are marked `provided`.
- Build with `mvn clean package`. Database-backed behavior requires a reachable
  MySQL server and valid `DB_*` credentials; browser behavior requires the app to
  be deployed to Tomcat. The login/register pages load jQuery from a CDN, so those
  pages need internet access for the client-side validation script.
