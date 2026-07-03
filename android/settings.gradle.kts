pluginManagement {
    repositories {
        // 阿里集团内网 Maven(需在办公网/VPN)
        maven {
            url = uri("https://mvnrepo.alibaba-inc.com/mvn/repository")
            isAllowInsecureProtocol = true
        }
        maven {
            url = uri("https://mvnrepo.alibaba-inc.com/mvn/public")
            isAllowInsecureProtocol = true
        }
        // 阿里云公共镜像(万一内网源缺 plugin,从这里补)
        maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        maven { url = uri("https://maven.aliyun.com/repository/central") }
        // 官方保底(基本用不到)
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // 阿里集团内网
        maven {
            url = uri("https://mvnrepo.alibaba-inc.com/mvn/repository")
            isAllowInsecureProtocol = true
        }
        // 公共镜像
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        maven { url = uri("https://maven.aliyun.com/repository/central") }
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        // 官方保底
        google()
        mavenCentral()
    }
}

rootProject.name = "宜"
include(":app")
