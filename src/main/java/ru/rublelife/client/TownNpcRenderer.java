package ru.rublelife.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.VillagerResemblingModel;
import net.minecraft.util.Identifier;
import ru.rublelife.entity.TownNpcEntity;

public class TownNpcRenderer extends MobEntityRenderer<TownNpcEntity, VillagerResemblingModel<TownNpcEntity>> {
    private static final Identifier TEXTURE = Identifier.ofVanilla("textures/entity/villager/villager.png");

    public TownNpcRenderer(EntityRendererFactory.Context context) {
        super(context, new VillagerResemblingModel<>(context.getPart(EntityModelLayers.VILLAGER)), 0.5f);
    }

    @Override
    public Identifier getTexture(TownNpcEntity entity) {
        return TEXTURE;
    }
}
