package net.minecraft.server;

import com.google.common.collect.Sets;

import java.util.*;

public class AttributeMapServer extends AttributeMapBase {
    private final Set<AttributeInstance> e = Sets.newHashSet();

    protected final Map<String, AttributeInstance> d = new HashMap<>();

    public AttributeModifiable e(IAttribute paramIAttribute) {
        return (AttributeModifiable) super.a(paramIAttribute);
    }

    public AttributeModifiable b(String paramString) {
        AttributeInstance attributeInstance = super.a(paramString);
        if (attributeInstance == null)
            attributeInstance = this.d.get(paramString);
        return (AttributeModifiable) attributeInstance;
    }

    public AttributeInstance b(IAttribute paramIAttribute) {
        AttributeInstance attributeInstance = super.b(paramIAttribute);
        if (paramIAttribute instanceof AttributeRanged && ((AttributeRanged) paramIAttribute).g() != null)
            this.d.put(((AttributeRanged) paramIAttribute).g(), attributeInstance);
        return attributeInstance;
    }

    protected AttributeInstance c(IAttribute paramIAttribute) {
        return new AttributeModifiable(this, paramIAttribute);
    }

    public void a(AttributeInstance paramAttributeInstance) {
        if (paramAttributeInstance.getAttribute().c())
            this.e.add(paramAttributeInstance);
        for (IAttribute iAttribute : this.c.get(paramAttributeInstance.getAttribute())) {
            AttributeModifiable attributeModifiable = e(iAttribute);
            if (attributeModifiable != null)
                attributeModifiable.f();
        }
    }

    public Set<AttributeInstance> getAttributes() {
        return this.e;
    }

    public Collection<AttributeInstance> c() {
        HashSet<AttributeInstance> hashSet = Sets.newHashSet();
        for (AttributeInstance attributeInstance : a()) {
            if (attributeInstance.getAttribute().c())
                hashSet.add(attributeInstance);
        }
        return hashSet;
    }

    // Beanes - useful attribute set
    public Collection<AttributeInstance> getUsefulAttributes(boolean horse) {
        Set<AttributeInstance> hashset = new HashSet<>();

        for (AttributeInstance attributeinstance : this.a()) {
            if (attributeinstance.getAttribute().c()) {
                // Don't send default attribute values, these are initialized on the client
                // This method is only used by spawning the entity
                if (attributeinstance.getAttribute().b() == attributeinstance.getValue() && (!horse || attributeinstance.getAttribute() != GenericAttributes.maxHealth)) {
                    continue;
                }

                // Only send movement speed for horses not other entities
                if (attributeinstance.getAttribute() == GenericAttributes.MOVEMENT_SPEED && !horse) {
                    continue;
                }

                hashset.add(attributeinstance);
            }
        }

        return hashset;
    }
}
