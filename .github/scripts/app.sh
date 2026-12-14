# Sourced with the app name as $1. Sets `package` (Play application id) and `scope`, the git pathspecs whose
# changes release the app: its own directory and the shared build files.
case $1 in
  saff) package=com.vdhsn.saff.launcher ;;
  iris) package=com.vdhsn.iris ;;
  *) echo "unknown app: $1" >&2; exit 1 ;;
esac
scope=("apps/$1" gradle build-logic mise.toml settings.gradle.kts build.gradle.kts gradle.properties)
