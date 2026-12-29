package com.goosker.levelzoverhaul;

import com.terraformersmc.modmenu.api.ModMenuApi;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import net.minecraft.class_2561;
import net.minecraft.class_437;

public final class BalanceModMenu implements ModMenuApi {
    @Override public ConfigScreenFactory<?> getModConfigScreenFactory(){return BalanceModMenu::screen;}
    public static class_437 screen(class_437 parent){
        boolean editable=BalanceClient.canEdit();
        var draft=BalanceConfig.snapshot();
        var builder=ConfigBuilder.create().setParentScreen(parent)
            .setTitle(class_2561.method_43470(editable?"LevelZ Balance":"LevelZ Balance — server read-only"))
            .setEditable(editable).setSavingRunnable(()->BalanceClient.save(draft));
        var entries=builder.entryBuilder();
        for(var s:BalanceConfig.Setting.values()){
            var category=builder.getOrCreateCategory(class_2561.method_43470(s.category));
            String hint=s.category.equals("Global XP")?"Percent of the previous blue LevelZ XP award. 0% disables this source."
                    :"Maximum at skill level 50. Scales linearly from level 0.";
            category.addEntry(entries.startIntSlider(class_2561.method_43470(s.label),draft.get(s),s.min,s.max)
                .setDefaultValue(s.defaultValue).setTextGetter(v->class_2561.method_43470(v+s.suffix))
                .setTooltipSupplier(()->java.util.Optional.of(new class_2561[]{class_2561.method_43470(hint)}))
                .setSaveConsumer(v->draft.put(s,v)).build());
        }
        return builder.build();
    }
}
