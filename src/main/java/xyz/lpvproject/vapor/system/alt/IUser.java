package xyz.lpvproject.vapor.system.alt;

import net.minecraft.client.User;

public interface IUser {
    void setUsername(String username);
    void setUUID(String uuid);
    void setToken(String token);
    void setSessionType(User.Type type);
}
