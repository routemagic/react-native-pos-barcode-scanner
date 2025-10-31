const { withProjectBuildGradle } = require("expo/config-plugins");

// GitLab Maven repository URL for chainway library
const GITLAB_MAVEN_URL =
  "https://gitlab.com/api/v4/projects/46939767/packages/maven";

/**
 * Config plugin to add GitLab Maven repository to Android project build.gradle
 * @param {import('expo/config-plugins').ExpoConfig} config
 * @returns {import('expo/config-plugins').ExpoConfig}
 */
const withGitLabMavenRepository = (config) => {
  // For Android: Add GitLab Maven repository
  config = withProjectBuildGradle(config, (config) => {
    // Modify the build.gradle content
    if (config.modResults.contents) {
      const buildGradle = config.modResults.contents;

      // Check if the GitLab Maven repository is already added
      if (buildGradle.includes(GITLAB_MAVEN_URL)) {
        return config;
      }

      // Add the GitLab Maven repository to allprojects.repositories section
      const allProjectsRegex = /(allprojects\s*\{[\s\S]*?repositories\s*\{)/;

      if (allProjectsRegex.test(buildGradle)) {
        config.modResults.contents = buildGradle.replace(
          allProjectsRegex,
          `$1
        maven {
            url "${GITLAB_MAVEN_URL}"
        }`
        );
      } else {
        // If allprojects block doesn't exist, log a warning
        console.warn(
          "Could not find allprojects.repositories block in build.gradle"
        );
      }
    }

    return config;
  });

  // For iOS: Do nothing as per requirements
  return config;
};

module.exports = withGitLabMavenRepository;
