import fs from 'fs-extra';

const srcDirPath = "dist";
const dstDirPath = "../src/main/resources/static";

async function copyDist() {
    try {
        // dist 내용을 static으로 복사 (기존 파일은 덮어씀, 삭제는 안 함)
        await fs.copy(srcDirPath, dstDirPath, { overwrite: true });

        console.log("✅ dist 폴더를 static으로 복사 완료 (기존 static 유지)");
    } catch (err) {
        console.error("❌ 에러 발생:", err);
    }
}

copyDist();