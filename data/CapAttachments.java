package local.rctlevelcapcommand.data;

import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import local.rctlevelcapcommand.RctLevelCapCommandMod;

public final class CapAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, RctLevelCapCommandMod.MOD_ID);

    public static final Supplier<AttachmentType<Integer>> LEVEL_CAP_OVERRIDE =
            ATTACHMENTS.register("level_cap_override",
                    () -> AttachmentType.builder(() -> -1).serialize(Codec.INT).copyOnDeath().build());

    public static final Supplier<AttachmentType<Integer>> LEVEL_CAP_OFFSET =
            ATTACHMENTS.register("level_cap_offset",
                    () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).copyOnDeath().build());

    private CapAttachments() {
    }
}
