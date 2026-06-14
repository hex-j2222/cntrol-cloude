#!/bin/sh
app_path=$0
while
    APP_HOME=${app_path%"${app_path##*/}"}
    [ -h "$app_path" ]
do
    ls=$( ls -ld "$app_path" )
    link=${ls#*' -> '}
    case $link in
      /*)   app_path=$link ;;
      *)    app_path=$APP_HOME$link ;;
    esac
done
APP_HOME=$( cd "${APP_HOME:-./}" && pwd -P ) || exit
APP_NAME="Gradle"
APP_BASE_NAME=${0##*/}
JVM_OPTS="-Xmx64m -Xms64m"
CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar

warn() { echo "$*" >&2; }
die() { echo; echo "$*"; echo; exit 1; } >&2

cygwin=false; darwin=false; nonstop=false
case "$( uname )" in
  CYGWIN*)  cygwin=true ;;
  Darwin*)  darwin=true ;;
  NONSTOP*) nonstop=true ;;
esac

if [ -n "$JAVA_HOME" ]; then
    JAVACMD=$JAVA_HOME/bin/java
    [ ! -x "$JAVACMD" ] && die "ERROR: JAVA_HOME invalid: $JAVA_HOME"
else
    JAVACMD=java
    command -v java > /dev/null 2>&1 || die "ERROR: no java found in PATH"
fi

if ! "$cygwin" && ! "$darwin" && ! "$nonstop"; then
    MAX_FD=$( ulimit -H -n ) || warn "Could not query max fd"
    case $MAX_FD in ''|soft) ;; *)
        ulimit -n "$MAX_FD" || warn "Could not set max fd" ;;
    esac
fi

exec "$JAVACMD" \
    $JVM_OPTS \
    $JAVA_OPTS \
    $GRADLE_OPTS \
    "-Dorg.gradle.appname=$APP_BASE_NAME" \
    -classpath "$CLASSPATH" \
    org.gradle.wrapper.GradleWrapperMain \
    "$@"
