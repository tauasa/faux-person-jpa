# Releasing

A release is a GitHub release with one zip that runs anywhere Java 17 or
later does. Nothing goes to Maven Central.

1. On a branch, set `<version>` in `pom.xml` and SPEC.md's coordinates to the
   release (no `-SNAPSHOT`), merge it through a pull request, and pull `main`.
2. Build the zip:

   ```bash
   ./release-zip.sh
   ```

   It runs the tests, then builds `target/release/faux-person-jpa-<version>.zip`
   holding the jar, `lib/`, LICENSE and NOTICE. It unpacks the zip into a
   temporary folder and starts the jar from there, saving 5 people to an
   in-memory database, and fails if that doesn't work. Then it writes
   `SHA256SUMS`. It refuses a `-SNAPSHOT` version.
3. Tag `main` and publish, with the zip and the checksum:

   ```bash
   git tag -a v<version> -m "faux-person-jpa <version>"
   git push origin v<version>
   gh release create v<version> target/release/* --title "faux-person-jpa <version>" --notes-file <notes>
   ```

4. On a branch, set `<version>` and SPEC.md's coordinates to the next
   `-SNAPSHOT`, and merge it.

A new dependency, or a new version of one, can change what NOTICE has to
list. Check `target/lib/` against it before a release.
