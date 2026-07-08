package chenjunfu2.getallitems.client;

import com.google.gson.GsonBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.resource.Resource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Language;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class GetAllItemsClient implements ClientModInitializer {
	public static final String MOD_ID = "get-all-items";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	
	public static HashMap<String, Item> itemRegistry = new HashMap<>();
	
	@Override
    public void onInitializeClient() {
        LOGGER.info("itemRegistry init!"); // 物品注册表已通过 Mixin 填好

        // 注册客户端命令 /export-all-items
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("export-all-items")
                    .executes(context -> {
                        // 命令触发时才执行导出，确保资源管理器可用
						context.getSource().sendFeedback(Text.literal("导出中"));
                        boolean b = exportItems();
						context.getSource().sendFeedback(Text.literal(b ? "导出完成" : "导出失败"));
                        return 1;
                    })
            );
        });
    }
	
	public boolean exportItems()
	{
		LOGGER.info("write items to file");
		
		//获取语言
		var zh_cn = loadTranslations("zh_cn");
		var en_us = loadTranslations("en_us");
		
		//根据物品堆叠上限数量进行分组与排序
		Map<Integer, List<String>> itemStackCount = new HashMap<>();
		for (var itemName : itemRegistry.keySet())
		{
			Item item = itemRegistry.get(itemName);
    		String translationKey = item.getTranslationKey();
			
    		String zh_translated = zh_cn.get(translationKey);
    		String en_translated = en_us.get(translationKey);
		
    		String displayName = itemName + ": ";
			displayName += (zh_translated != null) ? zh_translated : "";
			displayName += ": ";
			displayName += (en_translated != null) ? en_translated : "";
			
			var itemCount = itemRegistry.get(itemName).getMaxCount();
			itemStackCount.computeIfAbsent(itemCount, k -> new ArrayList<>()).add(displayName);
		}
		
		//排序
		List<Integer> sortedKeys = new ArrayList<>(itemStackCount.keySet());
		Collections.sort(sortedKeys);
		
		//初始化有序格式并序列化为Json
		List<Map<String, Object>> jsonList = new ArrayList<>();
		for (var itemCount : sortedKeys)
		{
			Map<String, Object> entry = new LinkedHashMap<>();//有序Map
			entry.put("Count", itemCount);
			entry.put("Items", itemStackCount.get(itemCount));
			jsonList.add(entry);
		}
		String json = new GsonBuilder().setPrettyPrinting().create().toJson(jsonList);
		
		//写入Json文件
		try {
			Path gameDir = Paths.get("").toAbsolutePath();
			Path outputFile = gameDir.resolve("all_items.json");
			
			Files.writeString(outputFile, json);
			LOGGER.info("Json file written: {}", outputFile);
			return true;
		} catch (IOException e) {
			LOGGER.error("Json file write fail: {}", e.toString());
			return false;
		}
	}
	
	public static Map<String, String> loadTranslations(String lang_name)
	{
    	Map<String, String> translations = new HashMap<>();
    	try {
    	    Optional<Resource> resourceOpt = MinecraftClient.getInstance()
    	            .getResourceManager()
    	            .getResource(Identifier.ofVanilla(String.format("lang/%s.json", lang_name)));
    	    if (resourceOpt.isPresent())
			{
    	        InputStream inputStream = resourceOpt.get().getInputStream();
    	        Language.load(inputStream, translations::put);
    	        inputStream.close();
    	    }
    	} catch (Exception e)
		{
    	    e.printStackTrace();
    	}
    	return translations;
	}
}