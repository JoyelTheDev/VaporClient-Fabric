package xyz.lpvproject.vapor.mixin;

import net.minecraft.client.User;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import xyz.lpvproject.vapor.system.alt.IUser;

@Mixin(User.class)
public class MixinUser implements IUser {
    @Shadow @Final @Mutable private String name;
    @Shadow @Final @Mutable private String uuid;
    @Shadow @Final @Mutable private String accessToken;
    @Shadow @Final @Mutable private User.Type type;

    @Override
    public void setUsername(String username) {
        this.name = username;
    }

    @Override
    public void setUUID(String uuid) {
        this.uuid = uuid;
    }

    @Override
    public void setToken(String token) {
        this.accessToken = token;
    }

    @Override
    public void setSessionType(User.Type type) {
        this.type = type;
    }
}
