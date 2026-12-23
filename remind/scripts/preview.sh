#!/usr/bin/env bash
# 미리보기 실행: 로컬 PostgreSQL 을 켜고 Spring Boot 를 5173 에서 띄운다.
# 화면(Thymeleaf)과 CSS/JS 는 소스 폴더에서 바로 읽어, 고친 뒤 새로고침하면 바로 보인다.
cd "$(dirname "$0")/.." || exit 1
sudo -n service postgresql start >/dev/null 2>&1 || true
export SPRING_THYMELEAF_PREFIX=file:src/main/resources/templates/
export SPRING_WEB_RESOURCES_STATIC_LOCATIONS=file:src/main/resources/static/
exec ./gradlew bootRun --no-daemon --console=plain
