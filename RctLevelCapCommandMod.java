package local.rctlevelcapcommand;

import local.rctlevelcapcommand.command.RctCapCommands;
import local.rctlevelcapcommand.data.CapAttachments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.common.Mod;

@Mod(RctLevelCapCommandMod.MOD_ID)
public final class RctLevelCapCommandMod {
    public static final String MOD_ID = "rctlevelcapcommand";

    public RctLevelCapCommandMod(IEventBus modEventBus) {
        CapAttachments.ATTACHMENTS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(RctCapCommands::register);
    }
}
