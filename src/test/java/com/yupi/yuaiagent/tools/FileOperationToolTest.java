package com.yupi.yuaiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: kwm
 * @Date: 2025/12/18/15:58
 * @Description:
 */
class FileOperationToolTest {

    @Test
    void readFile() {
        FileOperationTool tool = new FileOperationTool();
        String fileName = "编程导航.txt";
        String result = tool.readFile(fileName);
        assertNotNull(result);
    }

    @Test
    void writeFile() {
        FileOperationTool fileOperationTool = new FileOperationTool();
        String fileName = "邝文明.txt";
        String Content = "https://www.codefather.cn 程序员编程学习交流社区";
        fileOperationTool.writeFile(fileName,Content);
        String result = fileOperationTool.writeFile(fileName, Content);
        assertNotNull(result);
    }
}