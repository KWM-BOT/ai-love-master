package com.yupi.yuaiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: kwm
 * @Date: 2025/12/18/18:50
 * @Description:
 */
class TerminalCommandToolTest {

    @Test
    void executeCommand() {
        TerminalCommandTool terminalCommandTool = new TerminalCommandTool();
        String dir = terminalCommandTool.executeCommand("dir", 10L);
        System.out.println(dir);
    }

}