package dev.shadowhunter22.client.model;

import java.util.function.Function;

import dev.shadowhunter22.client.renderer.entity.state.OrbRenderState;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class OrbModel<S extends OrbRenderState> extends EntityModel<S> {
	public OrbModel(ModelPart root) {
		super(root, RenderTypes::entityTranslucentCull);
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition mesh = new MeshDefinition();

		PartDefinition part = mesh.getRoot();

		part.addOrReplaceChild(
				"root",
				CubeListBuilder
						.create()
						.texOffs(0, 0)
						.addBox(
								-1.5f, -3f, -1.5f, 3.0f, 3.0f, 3.0f,
								new CubeDeformation(0.0f)
						),
				PartPose.offset(0.0f, 24.0f, 0.0f)
		);

		return LayerDefinition.create(mesh, 16, 16);
	}
}