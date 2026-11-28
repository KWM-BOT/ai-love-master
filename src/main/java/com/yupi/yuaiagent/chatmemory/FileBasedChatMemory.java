package com.yupi.yuaiagent.chatmemory;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryo.util.DefaultInstantiatorStrategy;

import org.objenesis.strategy.StdInstantiatorStrategy;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;



import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: kwm
 * @Date: 2025/12/15/19:13
 * @Description:
 */
public class FileBasedChatMemory implements ChatMemory {

    private final String BASE_DIR;
    private static final Kryo kryo = new Kryo();

    static {
        kryo.setRegistrationRequired(false);
        // 配置Kryo使用StdInstantiatorStrategy来处理没有无参构造函数的类
        kryo.setInstantiatorStrategy(new DefaultInstantiatorStrategy(new StdInstantiatorStrategy()));
    }

    public FileBasedChatMemory(String dir){
        this.BASE_DIR = dir;
        File file = new File(dir);
        if(!file.exists()){
            file.mkdirs();
        }
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        List<Message> conversationMessages = getOrCreateConversation(conversationId);
        conversationMessages.addAll(messages);
        saveConversation(conversationId, conversationMessages);
    }

    private List<Message> getOrCreateConversation(String conversationId) {
        File conversationFile = new File(BASE_DIR, conversationId + ".dat");
        if (conversationFile.exists()) {
            try (Input input = new Input(new FileInputStream(conversationFile))) {
                return kryo.readObject(input, ArrayList.class);
            } catch (IOException e) {
                e.printStackTrace();
                return new ArrayList<>();
            }
        }
        return new ArrayList<>();
    }

    private void saveConversation(String conversationId, List<Message> messages) {
        File conversationFile = new File(BASE_DIR, conversationId + ".dat");
        try (Output output = new Output(new FileOutputStream(conversationFile))) {
            kryo.writeObject(output, messages);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Message> get(String conversationId, int lastN) {
        List<Message> messages = getOrCreateConversation(conversationId);
        if (lastN <= 0 || lastN >= messages.size()) {
            return messages;
        }
        return messages.subList(Math.max(0, messages.size() - lastN), messages.size());
    }

    @Override
    public void clear(String conversationId) {
        File conversationFile = new File(BASE_DIR, conversationId + ".dat");
        if (conversationFile.exists()) {
            conversationFile.delete();
        }
    }
}
