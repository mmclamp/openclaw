pluginManagement {
  repositories {
    maven { url = uri("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/") }
    maven { url = uri("https://mirrors.cloud.tencent.com/nexus/repository/gradle-plugins/") }
    maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }
  }
}

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    maven { url = uri("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/") }
    exclusiveContent {
      forRepository {
        ivy {
          name = "libsodiumNativeArchive"
          url = uri("file:///opt/local-nuget")
          patternLayout { artifact("[module]/[revision]/[module].[revision].[ext]") }
          metadataSources { artifact() }
        }
      }
      filter { includeModule("nuget", "libsodium") }
    }
  }
}

rootProject.name = "OpenClawNodeAndroid"
include(":app")
include(":benchmark")
include(":wear")
include(":wear-shared")
