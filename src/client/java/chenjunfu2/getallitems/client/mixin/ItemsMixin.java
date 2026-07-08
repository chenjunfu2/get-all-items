package chenjunfu2.getallitems.client.mixin;

import net.fabricmc.api.EnvType;import net.fabricmc.api.Environment;import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Function;

import static chenjunfu2.getallitems.client.GetAllItemsClient.itemRegistry;

@Mixin(Items.class)
@Environment(EnvType.CLIENT)
public abstract class ItemsMixin
{
	@Inject(at = @At("RETURN"), method = "Lnet/minecraft/item/Items;register(Lnet/minecraft/registry/RegistryKey;Ljava/util/function/Function;Lnet/minecraft/item/Item$Settings;)Lnet/minecraft/item/Item;")
	private static void copy_item(RegistryKey<Item> key, Function<Item.Settings, Item> factory, Item.Settings settings, CallbackInfoReturnable<Item> cir)
	{
		Item item = cir.getReturnValue();
		itemRegistry.put(key.getValue().toString(), item);//注册物品的时候自己保留一份注册表
	}
}