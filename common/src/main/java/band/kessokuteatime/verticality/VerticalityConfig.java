package band.kessokuteatime.verticality;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;

@Config(name = Verticality.ID)
public final class VerticalityConfig implements ConfigData {
	public boolean enabled;
	public boolean alternativeLayoutEnabled;
	public boolean upsideDownEnabled;
}
