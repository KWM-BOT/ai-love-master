package com.yupi.yuaiagent.agent;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.dashscope.agent.DashScopeAgentOptions;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.tool.ToolCallback;

import java.util.List;
import java.util.Timer;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: kwm
 * @Date: 2025/12/23/14:48
 * @Description:
 */

// 处理工具的代理类，具体实现了think和act方法，可以用作创建实例的父类
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public class ToolCallAgent extends ReActAgent {

    // 可用的工具
    private final ToolCallback[] availableTools;

    // 保存工具调用的响应结果（要调用那些工具）

    private ChatResponse toolCallChatResponse;

    // 工具调用管理者
    private final ToolCallingManager toolCallingManager;

    // 禁用 Spring Ai 内置的工具调用机制自己维护选项和消息上下文。
    private final ChatOptions chatOptions;

    public ToolCallAgent(ToolCallback[] availableTools) {
        super();
        this.availableTools = availableTools;
        this.toolCallingManager = ToolCallingManager.builder().build();
        // 禁用 Spring Ai 内置的工具调用机制自己维护选项和消息上下文。
        this.chatOptions = DashScopeChatOptions.builder().withProxyToolCalls(true).build();
    }


    @Override
    public boolean think() {
        // 1.校验提示词，凭借提示词
        if (StrUtil.isNotBlank(getNextStepPrompt())) {
            UserMessage userMessage = new UserMessage(getNextStepPrompt());
            getMessageList().add(userMessage);

        }
        // 2. 调用AI大模型，获取工具调用结果
        List<Message> messageList = getMessageList();
        Prompt prompt = new Prompt(messageList, this.chatOptions);
        try {
            ChatResponse chatResponse = getChatClient().prompt(prompt).system(getSystemctlPrompt()).tools(availableTools).call().chatResponse();
            // 记录响应用于等下Act
            this.toolCallChatResponse = chatResponse;

            // 3. 解析工具调用结果，获取要调用的工具
            // 助手消息
            AssistantMessage assistantMessage = chatResponse.getResult().getOutput();
            // 获取要调用的工具列表
            List<AssistantMessage.ToolCall> toolCalls = assistantMessage.getToolCalls();
            // 输出提示信息
            String result = assistantMessage.getText();
            log.info(getName() + "的思考" + result);
            log.info(getName() + "选择了" + toolCalls.size() + "个工具使用");
            String toolCallInfo = toolCalls.stream().map(toolCall -> String.format("工具名称：%s,参数: %s", toolCall.name(), toolCall.arguments())).collect(Collectors.joining("\n"));
            log.info(toolCallInfo);
            if (toolCallInfo.isEmpty()) {
                // 只有不调用工具时，才需要手动记录助手消息
                getMessageList().add(assistantMessage);
                return false;
            } else {
                // 需要调用工具时，无需记录助手信息，因为调用工具时会自动记录
                return true;
            }
        } catch (Exception e) {
            log.error(getName() + "的思考过程遇到了问题" + e.getMessage());
            getMessageList().add(new AssistantMessage("处理时遇到了问题" + e.getMessage()));
            return false;
        }

    }

    @Override
    public String act() {

        if (!toolCallChatResponse.hasToolCalls()) {
            return "没用工具调用";
        }
        Prompt prompt = new Prompt(getMessageList(), this.chatOptions);
        // 调用工具
        ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, toolCallChatResponse);
        // 记录消息上下文conversationhistory 已经包含了助手消息和工具调用返回的结果
        setMessageList(toolExecutionResult.conversationHistory());
        ToolResponseMessage last = (ToolResponseMessage) CollUtil.getLast(toolExecutionResult.conversationHistory());
        String collect = last.getResponses().stream().map(response -> "工具" + response.name() + "返回结果" + response.responseData()).collect(Collectors.joining("\n"));
        log.info(collect);

        return collect;


    }
}
