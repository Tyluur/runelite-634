package net.runelite.client;

import net.runelite.api.*;
import net.runelite.api.Menu;
import net.runelite.api.Point;
import net.runelite.api.clan.ClanChannel;
import net.runelite.api.clan.ClanSettings;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.dbtable.DBRowConfig;
import net.runelite.api.hooks.Callbacks;
import net.runelite.api.hooks.DrawCallbacks;
import net.runelite.api.vars.AccountType;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetConfigNode;
import net.runelite.api.widgets.WidgetInfo;
import net.runelite.api.worldmap.MapElementConfig;
import net.runelite.api.worldmap.WorldMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.inject.Singleton;
import javax.swing.*;
import java.awt.*;
import java.io.FileDescriptor;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.function.IntPredicate;

@Singleton
public class Client634Adapter extends Container implements Client {
    private final Object client;
    private final Client634 wrapper;
    private final ClassLoader loader;
    private final Canvas overlayCanvas; // real canvas for overlays
    private final JPanel overlayPanel; // ADD THIS FIELD

    // ADD THESE TWO FIELDS
    private DrawCallbacks drawCallbacks;
    private int gpuFlags;

    public Client634Adapter(Object client) {
        this.client = client;
        this.wrapper = new Client634(client);
        this.loader = client.getClass().getClassLoader();
        Component c = (Component) client;
        this.overlayCanvas = new Canvas();
        this.overlayPanel = new JPanel();
        setLayout(new BorderLayout());
        add(c, BorderLayout.CENTER);
    }

    // Replace getOverlayPanel with this:
    public JPanel getOverlayPanel() {
        return overlayPanel;
    }

    @Override
    public DrawCallbacks getDrawCallbacks() {
        return drawCallbacks; // WAS: return null
    }

    @Override
    public void setDrawCallbacks(DrawCallbacks drawCallbacks) {
        this.drawCallbacks = drawCallbacks; // WAS: empty
    }

    @Override
    public boolean isGpu() {
        return (gpuFlags & DrawCallbacks.GPU) != 0; // WAS: return false
    }

    @Override
    public void setGpuFlags(int gpuflags) {
        this.gpuFlags = gpuflags; // WAS: empty
    }

    @Override
    public Canvas getCanvas() {
        return overlayCanvas; // return the REAL displayable canvas
    }

    @Override
    public Callbacks getCallbacks() {
        return null;
    }

    public Object getClient() {
        return client;
    }

    @Override
    public String getBuildID() {
        return "";
    }

    @Override
    public int getEnvironment() {
        return 0;
    }

    @Override
    public int getBoostedSkillLevel(Skill skill) {
        return 0;
    }

    @Override
    public int getRealSkillLevel(Skill skill) {
        return 0;
    }

    @Override
    public int getTotalLevel() {
        return 0;
    }

    @Override
    public MessageNode addChatMessage(ChatMessageType type, @NotNull String name, String message, String sender) {
        return null;
    }

    @Override
    public MessageNode addChatMessage(ChatMessageType type, @NotNull String name, String message, String sender, boolean postEvent) {
        return null;
    }

    @Override
    public GameState getGameState() {
        int s = wrapper.getGameState();

        return s >= 3 ? GameState.LOGGED_IN : s > 0 ? GameState.LOGIN_SCREEN : GameState.STARTING;
    }

    @Override
    public void setGameState(GameState gameState) {

    }

    @Override
    public void stopNow() {

    }

    @Override
    public @Nullable String getLauncherDisplayName() {
        return "";
    }

    @Override
    public String getUsername() {
        return "";
    }

    @Override
    public void setUsername(String name) {

    }

    @Override
    public void setPassword(String password) {

    }

    @Override
    public void setOtp(String otp) {

    }

    @Override
    public int getCurrentLoginField() {
        return 0;
    }

    @Override
    public int getLoginIndex() {
        return 0;
    }

    @Override
    public AccountType getAccountType() {
        return null;
    }

    @Override
    public int getTickCount() {
        return wrapper.getGameCycle();
    }

    @Override
    public void setTickCount(int tickCount) {

    }

    @Override
    public void setInventoryDragDelay(int delay) {

    }

    @Override
    public String getWorldHost() {
        return "";
    }

    @Override
    public EnumSet<WorldType> getWorldType() {
        return null;
    }

    @Override
    public int getCameraMode() {
        return 0;
    }

    @Override
    public void setCameraMode(int mode) {

    }

    @Override
    public double getCameraFocalPointX() {
        return 0;
    }

    @Override
    public void setCameraFocalPointX(double x) {

    }

    @Override
    public double getCameraFocalPointY() {
        return 0;
    }

    @Override
    public void setCameraFocalPointY(double y) {

    }

    @Override
    public double getCameraFocalPointZ() {
        return 0;
    }

    @Override
    public void setCameraFocalPointZ(double z) {

    }

    @Override
    public void setFreeCameraSpeed(int speed) {

    }

    @Override
    public int getOculusOrbState() {
        return 0;
    }

    @Override
    public void setOculusOrbState(int state) {

    }

    @Override
    public void setOculusOrbNormalSpeed(int speed) {

    }

    @Override
    public int getOculusOrbFocalPointX() {
        return 0;
    }

    @Override
    public int getOculusOrbFocalPointY() {
        return 0;
    }

    @Override
    public void openWorldHopper() {

    }

    @Override
    public void hopToWorld(World world) {

    }

    @Override
    public void setSkyboxColor(int skyboxColor) {

    }

    @Override
    public int getSkyboxColor() {
        return 0;
    }

    @Override
    public void setExpandedMapLoading(int chunks) {

    }

    @Override
    public int getExpandedMapLoading() {
        return 0;
    }

    @Override
    public int get3dZoom() {
        return 0;
    }

    @Override
    public int getCenterX() {
        return 0;
    }

    @Override
    public int getCenterY() {
        return 0;
    }

    @Override
    public TextureProvider getTextureProvider() {
        return null;
    }

    @Override
    public int getRasterizer3D_clipMidX2() {
        return 0;
    }

    @Override
    public int getRasterizer3D_clipNegativeMidX() {
        return 0;
    }

    @Override
    public int getRasterizer3D_clipNegativeMidY() {
        return 0;
    }

    @Override
    public int getRasterizer3D_clipMidY2() {
        return 0;
    }

    @Override
    public void checkClickbox(Projection projection, Model model, int orientation, int x, int y, int z, long hash) {

    }

    @Override
    public boolean isWidgetSelected() {
        return false;
    }

    @Override
    public void setWidgetSelected(boolean selected) {

    }

    @Override
    public @Nullable Widget getSelectedWidget() {
        return null;
    }

    @Override
    public @Nullable Widget getFocusedInputFieldWidget() {
        return null;
    }

    @Override
    public NodeCache getItemCompositionCache() {
        return null;
    }

    @Override
    public NodeCache getObjectCompositionCache() {
        return null;
    }

    @Override
    public NodeCache getAnimationCache() {
        return null;
    }

    @Override
    public SpritePixels[] getCrossSprites() {
        return new SpritePixels[0];
    }

    @Override
    public EnumComposition getEnum(int id) {
        return null;
    }

    @Override
    public void draw2010Menu(int alpha) {

    }

    @Override
    public void drawOriginalMenu(int alpha) {

    }

    @Override
    public void resetHealthBarCaches() {

    }

    @Override
    public int getItemCount() {
        return 0;
    }

    @Override
    public void setAllWidgetsAreOpTargetable(boolean value) {

    }

    @Override
    public void setGeSearchResultCount(int count) {

    }

    @Override
    public void setGeSearchResultIds(short[] ids) {

    }

    @Override
    public void setGeSearchResultIndex(int index) {

    }

    @Override
    public void setLoginScreen(SpritePixels pixels) {

    }

    @Override
    public void setShouldRenderLoginScreenFire(boolean val) {

    }

    @Override
    public boolean isKeyPressed(int keycode) {
        return false;
    }

    @Override
    public long[] getCrossWorldMessageIds() {
        return new long[0];
    }

    @Override
    public int getCrossWorldMessageIdsIndex() {
        return 0;
    }

    @Override
    public @Nullable ClanChannel getClanChannel() {
        return null;
    }

    @Override
    public @Nullable ClanChannel getGuestClanChannel() {
        return null;
    }

    @Override
    public @Nullable ClanSettings getClanSettings() {
        return null;
    }

    @Override
    public @Nullable ClanSettings getGuestClanSettings() {
        return null;
    }

    @Override
    public @Nullable ClanChannel getClanChannel(int clanId) {
        return null;
    }

    @Override
    public @Nullable ClanSettings getClanSettings(int clanId) {
        return null;
    }

    @Override
    public void setUnlockedFps(boolean unlock) {

    }

    @Override
    public void setUnlockedFpsTarget(int fps) {

    }

    @Override
    public Deque<AmbientSoundEffect> getAmbientSoundEffects() {
        return null;
    }

    @Override
    public void setIdleTimeout(int ticks) {

    }

    @Override
    public int getIdleTimeout() {
        return 0;
    }

    @Override
    public boolean isMinimapZoom() {
        return false;
    }

    @Override
    public void setMinimapZoom(boolean minimapZoom) {

    }

    @Override
    public double getMinimapZoom() {
        return 0;
    }

    @Override
    public void setMinimapZoom(double zoom) {

    }

    @Override
    public void setMinimapTileDrawer(TileFunction drawTile) {

    }

    @Override
    public Rasterizer getRasterizer() {
        return null;
    }

    @Override
    public void menuAction(int p0, int p1, MenuAction action, int id, int itemId, String option, String target) {

    }

    @Override
    public WorldView getWorldView(int id) {
        return null;
    }

    @Override
    public WorldView getTopLevelWorldView() {
        return null;
    }

    @Override
    public boolean isCameraShakeDisabled() {
        return false;
    }

    @Override
    public void setCameraShakeDisabled(boolean disabled) {

    }

    @Override
    public int getDraw2DMask() {
        return 0;
    }

    @Override
    public void setDraw2DMask(int mask) {

    }

    @Override
    public int[][][] getInstanceTemplateChunks() {
        return new int[0][][];
    }

    @Override
    public int[][] getXteaKeys() {
        return new int[0][];
    }

    @Override
    public boolean isInInstancedRegion() {
        return false;
    }

    @Override
    public int[] getMapRegions() {
        return new int[0];
    }

    @Override
    public void setConfiguration(ClientConfiguration configuration) {

    }

    @Override
    public void resizeCanvas() {
        Component c = (Component) client;
        int w = getCanvasWidth();
        int h = getCanvasHeight();
        c.setSize(w, h);
        c.setPreferredSize(new Dimension(w, h));
        overlayCanvas.setSize(w, h);
        overlayCanvas.setPreferredSize(new Dimension(w, h));
        revalidate();
    }

    @Override
    public Thread getClientThread() {
        return null;
    }

    @Override
    public boolean isClientThread() {
        return false;
    }

    @Override
    public void unblockStartup() {

    }

    @Override
    public int getCanvasWidth() {
        return 765;
    }

    @Override
    public int getViewportHeight() {
        return 0;
    }

    @Override
    public int getViewportWidth() {
        return 0;
    }

    @Override
    public int getViewportXOffset() {
        return 0;
    }

    @Override
    public int getViewportYOffset() {
        return 0;
    }

    @Override
    public int getScale() {
        return 0;
    }

    @Override
    public net.runelite.api.Point getMouseCanvasPosition() {
        try {
            Component c = (Component) client;
            java.awt.Point p = c.getMousePosition();
            return p != null ? new net.runelite.api.Point(p.x, p.y) : new net.runelite.api.Point(-1, -1);
        } catch (Exception e) {
            return new net.runelite.api.Point(-1, -1);
        }
    }

    @Override
    public void initialize() {
        // Force heavyweight popup to avoid mixing issues
        javax.swing.JPopupMenu.setDefaultLightWeightPopupEnabled(false);
    }

    @Override
    public int getCanvasHeight() {
        return 503;
    }

    @Override
    public Dimension getRealDimensions() {
        return new Dimension(765, 503);
    }

    @Override
    public void changeWorld(World world) {

    }

    @Override
    public World createWorld() {
        return null;
    }

    @Override
    public SpritePixels drawInstanceMap(int z) {
        return null;
    }

    @Override
    public void runScript(Object... args) {

    }

    @Override
    public ScriptEventBuilder createScriptEventBuilder(Object... args) {
        return null;
    }

    @Override
    public boolean hasHintArrow() {
        return false;
    }

    @Override
    public int getHintArrowType() {
        return 0;
    }

    @Override
    public void clearHintArrow() {

    }

    @Override
    public void setHintArrow(WorldPoint point) {

    }

    @Override
    public void setHintArrow(LocalPoint point) {

    }

    @Override
    public void setHintArrow(Player player) {

    }

    @Override
    public void setHintArrow(NPC npc) {

    }

    @Override
    public WorldPoint getHintArrowPoint() {
        return null;
    }

    @Override
    public Player getHintArrowPlayer() {
        return null;
    }

    @Override
    public NPC getHintArrowNpc() {
        return null;
    }

    @Override
    public IntPredicate getAnimationInterpolationFilter() {
        return null;
    }

    @Override
    public void setAnimationInterpolationFilter(IntPredicate filter) {

    }

    @Override
    public int[] getBoostedSkillLevels() {
        return new int[0];
    }

    @Override
    public int[] getRealSkillLevels() {
        return new int[0];
    }

    @Override
    public int[] getSkillExperiences() {
        return new int[0];
    }

    @Override
    public void queueChangedSkill(Skill skill) {

    }

    @Override
    public Map<Integer, SpritePixels> getSpriteOverrides() {
        return Map.of();
    }

    @Override
    public Map<Integer, SpritePixels> getWidgetSpriteOverrides() {
        return Map.of();
    }

    @Override
    public void setCompass(SpritePixels spritePixels) {

    }

    @Override
    public NodeCache getWidgetSpriteCache() {
        return null;
    }

    @Override
    public Player getLocalPlayer() {
        try {
            Object p = loader.loadClass("Class132").getField("aPlayer_1907").get(null);
            return (Player) p; // 634 Player doesn't implement API, returns null for now
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public @Nullable NPC getFollower() {
        return null;
    }

    @Override
    public @NotNull ItemComposition getItemDefinition(int id) {
        return null;
    }

    @Override
    public @Nullable SpritePixels createItemSprite(int itemId, int quantity, int border, int shadowColor, int stackable, boolean noted, int scale) {
        return null;
    }

    @Override
    public NodeCache getItemModelCache() {
        return null;
    }

    @Override
    public NodeCache getItemSpriteCache() {
        return null;
    }

    @Override
    public @Nullable SpritePixels[] getSprites(IndexDataBase source, int archiveId, int fileId) {
        return new SpritePixels[0];
    }

    @Override
    public IndexDataBase getIndexSprites() {
        return null;
    }

    @Override
    public IndexDataBase getIndexScripts() {
        return null;
    }

    @Override
    public IndexDataBase getIndexConfig() {
        return null;
    }

    @Override
    public IndexDataBase getIndex(int id) {
        return null;
    }

    @Override
    public int getMouseCurrentButton() {
        return 0;
    }

    @Override
    public boolean isDraggingWidget() {
        return false;
    }

    @Override
    public @Nullable Widget getDraggedWidget() {
        return null;
    }

    @Override
    public @Nullable Widget getDraggedOnWidget() {
        return null;
    }

    @Override
    public void setDraggedOnWidget(Widget widget) {

    }

    @Override
    public int getDragTime() {
        return 0;
    }

    @Override
    public int getTopLevelInterfaceId() {
        return 0;
    }

    @Override
    public Widget[] getWidgetRoots() {
        return new Widget[0];
    }

    @Override
    public @Nullable Widget getWidget(WidgetInfo widget) {
        return null;
    }

    @Override
    public @Nullable Widget getWidget(int groupId, int childId) {
        return null;
    }

    @Override
    public @Nullable Widget getWidget(int componentId) {
        return null;
    }

    @Override
    public int getEnergy() {
        return 0;
    }

    @Override
    public int getWeight() {
        return 0;
    }

    @Override
    public String[] getPlayerOptions() {
        return new String[]{"", "", "", "", "Follow", "Trade", "", ""};
    }

    @Override
    public boolean[] getPlayerOptionsPriorities() {
        return new boolean[0];
    }

    @Override
    public int[] getPlayerMenuTypes() {
        return new int[0];
    }

    @Override
    public World[] getWorldList() {
        return new World[0];
    }

    @Override
    public @NotNull Menu getMenu() {
        return null;
    }

    @Override
    public MenuEntry createMenuEntry(int idx) {
        return null;
    }

    @Override
    public MenuEntry[] getMenuEntries() {
        return new MenuEntry[0];
    }

    @Override
    public void setMenuEntries(MenuEntry[] entries) {

    }

    @Override
    public boolean isMenuOpen() {
        return false;
    }

    @Override
    public boolean isMenuScrollable() {
        return false;
    }

    @Override
    public int getMenuScroll() {
        return 0;
    }

    @Override
    public void setMenuScroll(int scroll) {

    }

    @Override
    public int getMenuX() {
        return 0;
    }

    @Override
    public int getMenuY() {
        return 0;
    }

    @Override
    public int getMenuHeight() {
        return 0;
    }

    @Override
    public int getMenuWidth() {
        return 0;
    }

    @Override
    public int getMapAngle() {
        return 0;
    }

    @Override
    public int getPlane() {
        return wrapper.getPlane();
    }

    @Override
    public int getBaseX() {
        return wrapper.getBaseX();
    }

    @Override
    public int getBaseY() {
        return wrapper.getBaseY();
    }

    @Override
    public Projectile createProjectile(int id, int plane, int startX, int startY, int startZ, int startCycle, int endCycle, int slope, int startHeight, int endHeight, @Nullable Actor target, int targetX, int targetY) {
        return null;
    }

    @Override
    public Projectile createProjectile(int spotanimId, WorldPoint source, int sourceHeightOffset, @Nullable Actor sourceActor, WorldPoint target, int targetHeightOffset, @Nullable Actor targetActor, int startCycle, int endCycle, int slope, int startPos) {
        return null;
    }

    @Override
    public Deque<Projectile> getProjectiles() {
        return null;
    }

    @Override
    public Model applyTransformations(Model model, @Nullable Animation animA, int frameA, @Nullable Animation animB, int frameB) {
        return null;
    }

    @Override
    public SceneTilePaint createSceneTilePaint(int swColor, int seColor, int neColor, int nwColor, int texture, int minimapRgb, boolean flatShade) {
        return null;
    }

    @Override
    public CameraFocusableEntity getCameraFocusEntity() {
        return null;
    }

    @Override
    public @NotNull WorldView findWorldViewFromWorldPoint(WorldPoint point) {
        return null;
    }

    @Override
    public @Nullable FileDescriptor getSocketFD() {
        return null;
    }

    // Stubs for everything else – return safe defaults
    @Override
    public int getFPS() {
        return 50;
    }

    @Override
    public int getCameraX() {
        return 0;
    }

    @Override
    public double getCameraFpX() {
        return 0;
    }

    @Override
    public int getCameraY() {
        return 0;
    }

    @Override
    public double getCameraFpY() {
        return 0;
    }

    @Override
    public int getCameraZ() {
        return 0;
    }

    @Override
    public double getCameraFpZ() {
        return 0;
    }

    @Override
    public int getCameraPitch() {
        return 0;
    }

    @Override
    public double getCameraFpPitch() {
        return 0;
    }

    @Override
    public int getCameraYaw() {
        return 0;
    }

    @Override
    public double getCameraFpYaw() {
        return 0;
    }

    @Override
    public int getWorld() {
        return 0;
    }

    @Override
    public boolean isResized() {
        return false;
    }

    @Override
    public int getRevision() {
        return 0;
    }

    @Override
    public int[] getVarps() {
        return new int[0];
    }

    @Override
    public int[] getServerVarps() {
        return new int[0];
    }

    @Override
    public int getVar(int varbit) {
        return 0;
    }

    @Override
    public int getVarbitValue(int varbit) {
        return 0;
    }

    @Override
    public int getServerVarbitValue(int varbit) {
        return 0;
    }

    @Override
    public int getVarpValue(int varpId) {
        return 0;
    }

    @Override
    public int getServerVarpValue(int varpId) {
        return 0;
    }

    @Override
    public int getVarcIntValue(int varc) {
        return 0;
    }

    @Override
    public String getVarcStrValue(int var) {
        return "";
    }

    @Override
    public void setVarcStrValue(int var, String value) {

    }

    @Override
    public void setVarcIntValue(int var, int value) {

    }

    @Override
    public void setVarbit(int varbit, int value) {

    }

    @Override
    public @Nullable VarbitComposition getVarbit(int id) {
        return null;
    }

    @Override
    public int getVarbitValue(int[] varps, int varbitId) {
        return 0;
    }

    @Override
    public void setVarbitValue(int[] varps, int varbit, int value) {

    }

    @Override
    public void queueChangedVarp(int varp) {

    }

    @Override
    public WidgetNode openInterface(int componentId, int interfaceId, int modalMode) {
        return null;
    }

    @Override
    public void closeInterface(WidgetNode interfaceNode, boolean unload) {

    }

    @Override
    public HashTable<WidgetConfigNode> getWidgetFlags() {
        return null;
    }

    @Override
    public @Nullable WidgetConfigNode getWidgetConfig(Widget w) {
        return null;
    }

    @Override
    public HashTable<WidgetNode> getComponentTable() {
        return null;
    }

    @Override
    public GrandExchangeOffer[] getGrandExchangeOffers() {
        return new GrandExchangeOffer[0];
    }

    @Override
    public boolean isPrayerActive(Prayer prayer) {
        return false;
    }

    @Override
    public int getSkillExperience(Skill skill) {
        return 0;
    }

    @Override
    public long getOverallExperience() {
        return 0;
    }

    @Override
    public void refreshChat() {

    }

    @Override
    public Map<Integer, ChatLineBuffer> getChatLineMap() {
        return Map.of();
    }

    @Override
    public IterableHashTable<MessageNode> getMessages() {
        return null;
    }

    @Override
    public ObjectComposition getObjectDefinition(int objectId) {
        return null;
    }

    @Override
    public NPCComposition getNpcDefinition(int npcId) {
        return null;
    }

    @Override
    public StructComposition getStructComposition(int structID) {
        return null;
    }

    @Override
    public NodeCache getStructCompositionCache() {
        return null;
    }

    @Override
    public Object[] getDBTableField(int rowID, int column, int tupleIndex) {
        return new Object[0];
    }

    @Override
    public DBRowConfig getDBRowConfig(int rowID) {
        return null;
    }

    @Override
    public List<Integer> getDBRowsByValue(int table, int column, int tupleIndex, Object value) {
        return List.of();
    }

    @Override
    public List<Integer> getDBTableRows(int table) {
        return List.of();
    }

    @Override
    public MapElementConfig getMapElementConfig(int id) {
        return null;
    }

    @Override
    public IndexedSprite[] getMapScene() {
        return new IndexedSprite[0];
    }

    @Override
    public SpritePixels[] getMapDots() {
        return new SpritePixels[0];
    }

    @Override
    public int getGameCycle() {
        return 0;
    }

    @Override
    public SpritePixels[] getMapIcons() {
        return new SpritePixels[0];
    }

    @Override
    public IndexedSprite[] getModIcons() {
        return new IndexedSprite[0];
    }

    @Override
    public void setModIcons(IndexedSprite[] modIcons) {

    }

    @Override
    public IndexedSprite createIndexedSprite() {
        return null;
    }

    @Override
    public SpritePixels createSpritePixels(int[] pixels, int width, int height) {
        return null;
    }

    @Override
    public @Nullable LocalPoint getLocalDestinationLocation() {
        return null;
    }

    @Override
    public RuneLiteObject createRuneLiteObject() {
        return null;
    }

    @Override
    public void registerRuneLiteObject(RuneLiteObjectController controller) {

    }

    @Override
    public void removeRuneLiteObject(RuneLiteObjectController controller) {

    }

    @Override
    public boolean isRuneLiteObjectRegistered(RuneLiteObjectController controller) {
        return false;
    }

    @Override
    public @Nullable ModelData loadModelData(int id) {
        return null;
    }

    @Override
    public ModelData mergeModels(ModelData[] models, int length) {
        return null;
    }

    @Override
    public ModelData mergeModels(ModelData... models) {
        return null;
    }

    @Override
    public Model mergeModels(Model[] models, int length) {
        return null;
    }

    @Override
    public Model mergeModels(Model... models) {
        return null;
    }

    @Override
    public @Nullable Model loadModel(int id) {
        return null;
    }

    @Override
    public @Nullable Model loadModel(int id, short[] colorToFind, short[] colorToReplace) {
        return null;
    }

    @Override
    public Animation loadAnimation(int id) {
        return null;
    }

    @Override
    public int getMusicVolume() {
        return 0;
    }

    @Override
    public void setMusicVolume(int volume) {

    }

    @Override
    public void playSoundEffect(int id) {

    }

    @Override
    public void playSoundEffect(int id, int x, int y, int range) {

    }

    @Override
    public void playSoundEffect(int id, int x, int y, int range, int delay) {

    }

    @Override
    public void playSoundEffect(int id, int volume) {

    }

    @Override
    public List<MidiRequest> getActiveMidiRequests() {
        return List.of();
    }

    @Override
    public BufferProvider getBufferProvider() {
        return null;
    }

    @Override
    public int getMouseIdleTicks() {
        return 0;
    }

    @Override
    public long getMouseLastPressedMillis() {
        return 0;
    }

    @Override
    public int getKeyboardIdleTicks() {
        return 0;
    }

    @Override
    public void changeMemoryMode(boolean lowMemory) {

    }

    @Override
    public @Nullable ItemContainer getItemContainer(InventoryID inventory) {
        return null;
    }

    @Override
    public @Nullable ItemContainer getItemContainer(int id) {
        return null;
    }

    @Override
    public HashTable<ItemContainer> getItemContainers() {
        return null;
    }

    @Override
    public int getIntStackSize() {
        return 0;
    }

    @Override
    public void setIntStackSize(int stackSize) {

    }

    @Override
    public int[] getIntStack() {
        return new int[0];
    }

    @Override
    public int getObjectStackSize() {
        return 0;
    }

    @Override
    public void setObjectStackSize(int stackSize) {

    }

    @Override
    public Object[] getObjectStack() {
        return new Object[0];
    }

    @Override
    public int getArraySizes(int arrayId) {
        return 0;
    }

    @Override
    public int[] getArray(int arrayId) {
        return new int[0];
    }

    @Override
    public Widget getScriptActiveWidget() {
        return null;
    }

    @Override
    public Widget getScriptDotWidget() {
        return null;
    }

    @Override
    public boolean isFriended(String name, boolean mustBeLoggedIn) {
        return false;
    }

    @Override
    public @Nullable FriendsChatManager getFriendsChatManager() {
        return null;
    }

    @Override
    public FriendContainer getFriendContainer() {
        return null;
    }

    @Override
    public NameableContainer<Ignore> getIgnoreContainer() {
        return null;
    }

    @Override
    public Preferences getPreferences() {
        return null;
    }

    @Override
    public int getCameraYawTarget() {
        return 0;
    }

    @Override
    public int getCameraPitchTarget() {
        return 0;
    }

    @Override
    public void setCameraYawTarget(int cameraYawTarget) {

    }

    @Override
    public void setCameraPitchTarget(int cameraPitchTarget) {

    }

    @Override
    public void setCameraSpeed(float speed) {

    }

    @Override
    public void setCameraMouseButtonMask(int mask) {

    }

    @Override
    public void setCameraPitchRelaxerEnabled(boolean enabled) {

    }

    @Override
    public void setInvertYaw(boolean invertYaw) {

    }

    @Override
    public void setInvertPitch(boolean invertPitch) {

    }

    @Override
    public RenderOverview getRenderOverview() {
        return null;
    }

    @Override
    public WorldMap getWorldMap() {
        return null;
    }

    @Override
    public boolean isStretchedEnabled() {
        return false;
    }

    @Override
    public void setStretchedEnabled(boolean state) {

    }

    @Override
    public boolean isStretchedFast() {
        return false;
    }

    @Override
    public void setStretchedFast(boolean state) {

    }

    @Override
    public void setStretchedIntegerScaling(boolean state) {

    }

    @Override
    public void setStretchedKeepAspectRatio(boolean state) {

    }

    @Override
    public void setScalingFactor(int factor) {

    }

    @Override
    public void invalidateStretching(boolean resize) {

    }

    @Override
    public Dimension getStretchedDimensions() {
        return null;
    }

    @Override
    public long getAccountHash() {
        return 0;
    }

    @Override
    public List<Player> getPlayers() {
        return Collections.emptyList();
    }

    @Override
    public List<NPC> getNpcs() {
        return Collections.emptyList();
    }

    @Override
    public Map<Integer, Object> getVarcMap() {
        return Collections.emptyMap();
    }

}