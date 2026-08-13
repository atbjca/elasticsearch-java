#!/usr/bin/env bash

# 使用本地精确 Gradle bin 分发包预热 Wrapper，避免把工作站绝对路径写入仓库。
# Wrapper 当前未声明 distributionSha256Sum，因此使用文档批准的固定校验和。
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
WRAPPER_PROPERTIES="${WRAPPER_PROPERTIES:-${PROJECT_DIR}/gradle/wrapper/gradle-wrapper.properties}"
LOCAL_GRADLE_DIR="${LOCAL_GRADLE_DIR:-${HOME}/dev}"
GRADLE_USER_HOME="${GRADLE_USER_HOME:-${HOME}/.gradle}"
UNPACK="${UNPACK:-1}"
# 与 doc/TESTING.md 一致；仅当 Wrapper 未声明 distributionSha256Sum 时使用
APPROVED_SHA256_FALLBACK="f6b8596b10cce501591e92f229816aa4046424f3b24d771751b06779d58c8ec4"
REQUIRED_ARCHIVE="gradle-7.5.1-bin.zip"
REQUIRED_VERSION="7.5.1"

fail() {
  echo "错误：$*" >&2
  exit 1
}

read_property() {
  local key="$1"
  local value
  value="$(sed -n "s/^${key}=//p" "${WRAPPER_PROPERTIES}" | tail -n 1)"
  printf '%s\n' "${value}" | sed 's/\\:/:/g; s/\\=/=/g'
}

# Gradle Wrapper 使用 MD5(URL) 的 base-36 值作为缓存目录名。
gradle_wrapper_hash() {
  python3 - "$1" <<'PY'
import hashlib
import sys

number = int.from_bytes(hashlib.md5(sys.argv[1].encode()).digest(), "big")
digits = "0123456789abcdefghijklmnopqrstuvwxyz"
result = ""
while number:
    number, remainder = divmod(number, 36)
    result = digits[remainder] + result
print(result or "0")
PY
}

file_sha256() {
  shasum -a 256 "$1" | awk '{print $1}'
}

[[ -f "${WRAPPER_PROPERTIES}" ]] || fail "Gradle Wrapper 配置不存在：${WRAPPER_PROPERTIES}"
[[ "${UNPACK}" == "0" || "${UNPACK}" == "1" ]] || fail "UNPACK 只能是 0 或 1，当前值：${UNPACK}"

distribution_url="$(read_property distributionUrl)"
expected_sha256="$(read_property distributionSha256Sum | tr 'A-F' 'a-f')"
[[ "${distribution_url}" =~ ^https:// ]] || fail "distributionUrl 必须是可移植的 HTTPS URL：${distribution_url}"

if [[ ! "${expected_sha256}" =~ ^[0-9a-f]{64}$ ]]; then
  expected_sha256="${APPROVED_SHA256_FALLBACK}"
  echo "提示：Wrapper 未声明 distributionSha256Sum，使用文档批准校验和。"
fi

archive_name="${distribution_url##*/}"
[[ "${archive_name}" == "${REQUIRED_ARCHIVE}" ]] \
  || fail "本项目只接受精确发行包 ${REQUIRED_ARCHIVE}，Wrapper 实际要求：${archive_name}"

dist_name="${archive_name%.zip}"
hash="$(gradle_wrapper_hash "${distribution_url}")"
destination="${GRADLE_USER_HOME}/wrapper/dists/${dist_name}/${hash}"
extracted="${destination}/gradle-${REQUIRED_VERSION}"
cached_archive="${destination}/${archive_name}"
ok_marker="${destination}/${archive_name}.ok"
local_archive="${LOCAL_GRADLE_DIR}/${archive_name}"

if [[ -f "${ok_marker}" && -d "${extracted}" ]]; then
  echo "已就绪：${dist_name}（${hash}）"
  exit 0
fi

if [[ ! -f "${local_archive}" ]]; then
  echo "未在 ${LOCAL_GRADLE_DIR} 找到 Wrapper 要求的 ${archive_name}" >&2
  shopt -s nullglob
  other_archives=("${LOCAL_GRADLE_DIR}"/gradle-*.zip)
  if [[ ${#other_archives[@]} -gt 0 ]]; then
    echo "检测到其它发行包（不会用于替代 ${archive_name}）：" >&2
    for other_archive in "${other_archives[@]}"; do
      echo "  - $(basename "${other_archive}")" >&2
    done
  fi
  echo "请将精确 bin 包放入 ${LOCAL_GRADLE_DIR}，文件名必须为 ${archive_name}" >&2
  exit 1
fi

actual_sha256="$(file_sha256 "${local_archive}")"
if [[ "${actual_sha256}" != "${expected_sha256}" ]]; then
  echo "Gradle 发行包 SHA-256 校验失败：${local_archive}" >&2
  echo "期望：${expected_sha256}" >&2
  echo "实际：${actual_sha256}" >&2
  exit 1
fi

mkdir -p "${destination}"
cp "${local_archive}" "${cached_archive}"

if [[ "${UNPACK}" == "1" ]]; then
  echo "解压：${archive_name} -> ${destination}"
  unzip -q -o "${cached_archive}" -d "${destination}"
  [[ -d "${extracted}" ]] || fail "发行包解压后缺少 gradle-${REQUIRED_VERSION} 目录"
  touch "${ok_marker}"
  echo "已就绪：${dist_name}（${hash}）"
else
  echo "已校验并复制（未解压）：${archive_name} -> ${destination}"
fi
