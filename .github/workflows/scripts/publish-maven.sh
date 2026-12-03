set -x

branch=$(git rev-parse --abbrev-ref HEAD)

if [ "$branch" = "main" ]; then
  ./gradlew :designsystem:publishToSonatype :designsystem-catalog:publishToSonatype closeAndReleaseSonatypeStagingRepository -PremoveSnapshotSuffix
else
  ./gradlew :designsystem:publishToSonatype :designsystem-catalog:publishToSonatype
fi