from fastapi import FastAPI, HTTPException
import netron
import os
import urllib.parse
import result_file

app = FastAPI()


@app.get("/getView/{file_path:path}")
async def getView(file_path: str):
    """
    通过 GET 请求使用 Netron 查看模型文件
    file_path: URL 编码的文件路径
    """
    try:
        # 解码 URL 编码的路径
        decoded_path = urllib.parse.unquote(file_path)
        decoded_path = decoded_path.replace("\\", "/")

        # 检查文件是否存在
        if not os.path.exists(decoded_path):
            return result_file.Results.failure("文件不存在")

        # 启动 Netron
        netron.start(decoded_path)

        return result_file.Results.success()

    except Exception:
        return result_file.Results.failure("文件分析失败")


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="127.0.0.1", port=8000)