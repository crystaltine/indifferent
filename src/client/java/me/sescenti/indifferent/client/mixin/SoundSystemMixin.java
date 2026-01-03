package me.sescenti.indifferent.client.mixin;

import com.google.common.collect.Multimap;
import me.sescenti.indifferent.client.IndifferentConfig;
import net.minecraft.SharedConstants;
import net.minecraft.client.sound.*;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

@Mixin(SoundSystem.class)
public class SoundSystemMixin {

    @Unique
    private final Random rng = new Random();

    @Shadow private boolean started;
    @Shadow @Final private SoundManager soundManager;
    @Final @Shadow private SoundLoader soundLoader;
    @Final @Shadow private Map<SoundInstance, Channel.SourceManager> sources;
    @Final @Shadow private Multimap<SoundCategory, SoundInstance> sounds;
    @Final @Shadow private Map<SoundInstance, Integer> soundEndTicks;
    @Final @Shadow private Channel channel;
    @Shadow @Final private List<SoundInstanceListener> listeners;
    @Shadow private int ticks;

    @Shadow private float getAdjustedVolume(float volume, SoundCategory category) { return 0; };

    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;", at = @At("HEAD"), cancellable = true)
    public void playOverride(SoundInstance sound, CallbackInfoReturnable<SoundSystem.PlayResult> cir) {

        // dont do anything if challenge is disabled or if the sound is invalid
        if (!IndifferentConfig.CONFIG.isChallengeEnabled
                || !this.started
                || !sound.canPlay()) return;

        WeightedSoundSet weightedSoundSet = sound.getSoundSet(this.soundManager);

        if (weightedSoundSet == null) {
            if (!SharedConstants.SUBTITLES) {
                cir.setReturnValue(SoundSystem.PlayResult.NOT_STARTED);
                return;
            }
            weightedSoundSet = new WeightedSoundSet(sound.getId(), "FOR THE DEBUG!");
        }
        if (sound.getSound() == SoundManager.INTENTIONALLY_EMPTY_SOUND || sound.getSound() == SoundManager.MISSING_SOUND) {
            cir.setReturnValue(SoundSystem.PlayResult.NOT_STARTED);
            return;
        }

        if (!this.listeners.isEmpty()) {
            float j = !sound.isRelative() && sound.getAttenuationType() != SoundInstance.AttenuationType.NONE ? Math.max(sound.getVolume(), 1.0F) * (float)sound.getSound().getAttenuation() : Float.POSITIVE_INFINITY;

            for (SoundInstanceListener soundInstanceListener : this.listeners) {
                soundInstanceListener.onSoundPlayed(sound, weightedSoundSet, j);
            }
        }

//        String soundIdStr = sound.getSound() == null? "<null sound>" : sound.getSound().getIdentifier().toString();
//        System.out.printf("[indifferent/SoundSystemMixin] called w/ sound %s (%s)\n", soundIdStr, sound.getId().toString());

        Vec3d vec3d = new Vec3d(sound.getX(), sound.getY(), sound.getZ());
        CompletableFuture<Channel.SourceManager> completableFuture = this.channel.createSource(SoundEngine.RunMode.STATIC);
        Channel.SourceManager sourceManager = completableFuture.join();
        if (sourceManager == null) {
            //if (SharedConstants.isDevelopment) {
            //    System.out.println("[indifferent/SoundSystemMixin] Failed to create new sound handle\n");
            //}

            cir.setReturnValue(SoundSystem.PlayResult.NOT_STARTED);
        } else {
            //System.out.printf("[indifferent/SoundSystemMixin] Hijacked! Playing stone sound for event %s\n", sound.getId().toString());
            this.soundEndTicks.put(sound, this.ticks + 20);
            this.sources.put(sound, sourceManager);
            this.sounds.put(sound.getCategory(), sound);

            float volume = this.getAdjustedVolume(sound.getVolume(), sound.getCategory()) * 0.5f;
            if (volume == 0.0f) {
                if (!sound.shouldAlwaysPlay() && sound.getCategory() != SoundCategory.MUSIC) {
                    cir.setReturnValue(SoundSystem.PlayResult.NOT_STARTED);
                    return;
                }
            }
            sourceManager.run((source) -> {
                source.setPitch(1.0f);
                source.setVolume(sound.getSound() != null? volume : 0.5f);

                source.setLooping(false);
                source.setPosition(vec3d);
                source.setRelative(sound.isRelative());
            });

            int soundNumber = this.rng.nextInt(4) + 1;
            String soundPath = "minecraft:sounds/dig/stone" + soundNumber + ".ogg";

            this.soundLoader.loadStatic(Identifier.of(soundPath)).thenAccept((soundx) -> {
                //System.out.printf("[indifferent/SoundSystemMixin] Loaded StaticSound soundx %s", soundx.toString());
                sourceManager.run((source) -> {
                    source.setBuffer(soundx);
                    source.play();
                });
            });
            cir.setReturnValue(SoundSystem.PlayResult.STARTED);
        }
        /*

        // ORIGINAL METHOD BODY:

        if (!this.started) {
            return SoundSystem.PlayResult.NOT_STARTED;
        } else if (!sound.canPlay()) {
            return SoundSystem.PlayResult.NOT_STARTED;
        } else {
            WeightedSoundSet weightedSoundSet = sound.getSoundSet(this.soundManager);
            Identifier identifier = sound.getId();
            if (weightedSoundSet == null) {
                if (UNKNOWN_SOUNDS.add(identifier)) {
                    // System.out.printf("[indifferent/SoundSystemMixin] Unable to play unknown soundEvent: %s", identifier.toString());
                }

                if (!SharedConstants.SUBTITLES) {
                    return SoundSystem.PlayResult.NOT_STARTED;
                }

                weightedSoundSet = new WeightedSoundSet(identifier, "FOR THE DEBUG!");
            }

            Sound sound2 = sound.getSound();
            if (sound2 == SoundManager.INTENTIONALLY_EMPTY_SOUND) {
                return SoundSystem.PlayResult.NOT_STARTED;
            } else if (sound2 == SoundManager.MISSING_SOUND) {
                if (UNKNOWN_SOUNDS.add(identifier)) {
                    LOGGER.warn(MARKER, "Unable to play empty soundEvent: {}", identifier);
                }

                return SoundSystem.PlayResult.NOT_STARTED;
            } else {
                float f = sound.getVolume();
                float g = Math.max(f, 1.0F) * (float)sound2.getAttenuation();
                SoundCategory soundCategory = sound.getCategory();
                float h = this.getAdjustedVolume(f, soundCategory);
                float i = this.getAdjustedPitch(sound);
                SoundInstance.AttenuationType attenuationType = sound.getAttenuationType();
                boolean bl = sound.isRelative();
                if (!this.listeners.isEmpty()) {
                    float j = !bl && attenuationType != SoundInstance.AttenuationType.NONE ? g : Float.POSITIVE_INFINITY;
                    Iterator var13 = this.listeners.iterator();

                    while(var13.hasNext()) {
                        SoundInstanceListener soundInstanceListener = (SoundInstanceListener)var13.next();
                        soundInstanceListener.onSoundPlayed(sound, weightedSoundSet, j);
                    }
                }

                boolean bl2 = false;
                if (h == 0.0F) {
                    if (!sound.shouldAlwaysPlay() && soundCategory != SoundCategory.MUSIC) {
                        LOGGER.debug(MARKER, "Skipped playing sound {}, volume was zero.", sound2.getIdentifier());
                        return SoundSystem.PlayResult.NOT_STARTED;
                    }

                    bl2 = true;
                }

                Vec3d vec3d = new Vec3d(sound.getX(), sound.getY(), sound.getZ());
                boolean bl3 = shouldRepeatInstantly(sound);
                boolean bl4 = sound2.isStreamed();
                CompletableFuture<Channel.SourceManager> completableFuture = this.channel.createSource(sound2.isStreamed() ? SoundEngine.RunMode.STREAMING : SoundEngine.RunMode.STATIC);
                Channel.SourceManager sourceManager = (Channel.SourceManager)completableFuture.join();
                if (sourceManager == null) {
                    if (SharedConstants.isDevelopment) {
                        LOGGER.warn("Failed to create new sound handle");
                    }

                    return SoundSystem.PlayResult.NOT_STARTED;
                } else {
                    LOGGER.debug(MARKER, "Playing sound {} for event {}", sound2.getIdentifier(), identifier);
                    this.soundEndTicks.put(sound, this.ticks + 20);
                    this.sources.put(sound, sourceManager);
                    this.sounds.put(soundCategory, sound);
                    sourceManager.run((source) -> {
                        source.setPitch(i);
                        source.setVolume(h);
                        if (attenuationType == SoundInstance.AttenuationType.LINEAR) {
                            source.setAttenuation(g);
                        } else {
                            source.disableAttenuation();
                        }

                        source.setLooping(bl3 && !bl4);
                        source.setPosition(vec3d);
                        source.setRelative(bl);
                    });
                    if (!bl4) {
                        this.soundLoader.loadStatic(sound2.getLocation()).thenAccept((soundx) -> {
                            sourceManager.run((source) -> {
                                source.setBuffer(soundx);
                                source.play();
                            });
                        });
                    } else {
                        this.soundLoader.loadStreamed(sound2.getLocation(), bl3).thenAccept((stream) -> {
                            sourceManager.run((source) -> {
                                source.setStream(stream);
                                source.play();
                            });
                        });
                    }

                    if (sound instanceof TickableSoundInstance) {
                        this.tickingSounds.add((TickableSoundInstance)sound);
                    }

                    return bl2 ? SoundSystem.PlayResult.STARTED_SILENTLY : SoundSystem.PlayResult.STARTED;
                }
            }
        }
         */
    }
}
