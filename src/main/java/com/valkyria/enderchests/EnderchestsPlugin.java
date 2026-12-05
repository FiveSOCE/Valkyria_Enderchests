package com.valkyria.enderchests;

import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class EnderchestsPlugin extends JavaPlugin implements Listener {
 private static final int CHESTS=10, SIZE=54;
 private static final int[] BUTTONS={11,12,13,14,15,20,21,22,23,24};
 private static final String[] RANKS={"Hestia","Hermes","Demeter","Artemis","Apollo","Ares","Athena","Poseidon","Zeus","Zeus"};
 private final Map<UUID,Chest> open=new HashMap<>();
 private File file;
 private YamlConfiguration data;
 private boolean failed,resetting;
 private static final class Chest implements InventoryHolder {
  final UUID owner;final int number;Inventory inv;
  Chest(UUID owner,int number){this.owner=owner;this.number=number;}
  @Override public Inventory getInventory(){return inv;}
 }
 @Override public void onEnable(){
  saveDefaultConfig();file=new File(getDataFolder(),"enderchests.yml");data=new YamlConfiguration();
  try{if(file.exists())data.load(file);}catch(Exception e){failed=true;getLogger().severe("Cannot read storage; access locked: "+e);}
  Bukkit.getPluginManager().registerEvents(this,this);
  Objects.requireNonNull(getCommand("ec")).setTabCompleter((s,c,a,args)->{
   if(!(s instanceof Player p)||args.length!=1)return List.of();
   List<String> out=new ArrayList<>();
   for(int i=1;i<=limit(p);i++)if(Integer.toString(i).startsWith(args[0]))out.add(Integer.toString(i));
   return out;
  });
 }
 private void msg(CommandSender s,String m){s.sendMessage(ChatColor.translateAlternateColorCodes('&',getConfig().getString("messages.prefix","&5&lValkyria &8>> &r")+m));}
 private int baseLimit(Player p){for(int n=CHESTS;n>=1;n--)if(p.hasPermission("valkyriaenderchests.limit."+n))return n;return 0;}
 private int extraLimit(Player p){for(int n=9;n>=1;n--)if(p.hasPermission("valkyriaenderchests.extra."+n))return n;return 0;}
 private int limit(Player p){return Math.min(CHESTS,baseLimit(p)+extraLimit(p));}
 private boolean ready(Player p){return !failed&&!resetting&&p.hasPermission("valkyriaenderchests.use");}
 private String path(UUID id,int n){return "players."+id+".chests."+n;}
 private void persist()throws IOException{
  Path p=file.toPath().toAbsolutePath();Files.createDirectories(p.getParent());
  Path t=Files.createTempFile(p.getParent(),".ec-",".tmp");
  try{
   try(FileOutputStream out=new FileOutputStream(t.toFile())){
    out.write(data.saveToString().getBytes(java.nio.charset.StandardCharsets.UTF_8));out.getFD().sync();
   }
   Files.move(t,p,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
  }finally{Files.deleteIfExists(t);}
 }
 private boolean save(Chest c){
  if(c.number==0||resetting)return true;
  List<ItemStack> contents=new ArrayList<>(SIZE);
  for(ItemStack item:c.inv.getStorageContents())contents.add(item==null?null:item.clone());
  data.set(path(c.owner,c.number),contents);
  try{persist();return true;}catch(Exception e){failed=true;getLogger().severe("Enderchest save failed; storage locked: "+e);return false;}
 }
 private boolean closeExisting(Player p){
  Chest c=open.get(p.getUniqueId());
  if(c!=null){p.closeInventory();if(open.containsKey(p.getUniqueId()))return false;}
  return !failed;
 }
 private void select(Player p){
  if(!ready(p)||!closeExisting(p)){msg(p,"&cEnderchest access unavailable.");return;}
  Chest h=new Chest(p.getUniqueId(),0);h.inv=Bukkit.createInventory(h,45,"Your Enderchests");
  for(int i=0;i<CHESTS;i++){
   boolean unlocked=i+1<=limit(p);
   ItemStack item=new ItemStack(unlocked?Material.ENDER_CHEST:Material.RED_STAINED_GLASS_PANE);
   ItemMeta meta=item.getItemMeta();
   meta.setDisplayName((unlocked?"§a":"§c")+"Enderchest "+(i+1));
   meta.setLore(unlocked?List.of("§754 storage slots","§eClick to open"):List.of("§cLocked","§7Required rank: "+RANKS[i]));
   item.setItemMeta(meta);h.inv.setItem(BUTTONS[i],item);
  }
  p.openInventory(h.inv);
 }
 private void chest(Player p,int n){
  if(n<1||n>CHESTS){msg(p,"&cChoose a number from 1 to 10.");return;}
  if(!ready(p)||n>limit(p)){msg(p,"&cThis enderchest is locked or unavailable.");return;}
  if(p.getGameMode()==GameMode.CREATIVE||p.getGameMode()==GameMode.SPECTATOR){msg(p,"&cUse survival or adventure mode.");return;}
  if(!closeExisting(p))return;
  Chest h=new Chest(p.getUniqueId(),n);h.inv=Bukkit.createInventory(h,SIZE,"Enderchest "+n);
  List<?> values=data.getList(path(h.owner,n),List.of());
  for(int i=0;i<Math.min(SIZE,values.size());i++)if(values.get(i) instanceof ItemStack item)h.inv.setItem(i,item.clone());
  open.put(h.owner,h);
  p.openInventory(h.inv);
  if(p.getOpenInventory().getTopInventory().getHolder()!=h)open.remove(h.owner,h);
 }
 @Override public boolean onCommand(CommandSender s,Command c,String label,String[] a){
  if(!(s instanceof Player p)){msg(s,"&cPlayers only.");return true;}
  if(a.length==0){select(p);return true;}
  if(a.length!=1)return false;
  try{chest(p,Integer.parseInt(a[0]));}catch(NumberFormatException e){msg(p,"&cUse /ec or /ec 1-10.");}
  return true;
 }
 // Intercept the usual command labels before competing plugins' command dispatch.
 @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
 public void command(PlayerCommandPreprocessEvent e){
  String[] a=e.getMessage().substring(1).trim().split("\\s+");
  if(!Set.of("ec","enderchest","echest","essentials:ec","essentials:enderchest","essentials:echest").contains(a[0].toLowerCase(Locale.ROOT)))return;
  e.setCancelled(true);onCommand(e.getPlayer(),Objects.requireNonNull(getCommand("ec")),a[0],Arrays.copyOfRange(a,1,a.length));
 }
 @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
 public void physical(PlayerInteractEvent e){
  if(!getConfig().getBoolean("replace-physical-enderchests",true)||e.getAction()!=Action.RIGHT_CLICK_BLOCK||e.getClickedBlock()==null||e.getClickedBlock().getType()!=Material.ENDER_CHEST)return;
  e.setCancelled(true);if(e.getHand()==EquipmentSlot.HAND)select(e.getPlayer());
 }
 private boolean access(Player p,Chest h){return ready(p)&&p.getUniqueId().equals(h.owner)&&h.number<=limit(p)&&p.getGameMode()!=GameMode.CREATIVE&&p.getGameMode()!=GameMode.SPECTATOR;}
 @EventHandler(priority=EventPriority.HIGHEST)
 public void click(InventoryClickEvent e){
  if(!(e.getView().getTopInventory().getHolder() instanceof Chest h))return;
  if(!(e.getWhoClicked() instanceof Player p)){e.setCancelled(true);return;}
  if(h.number==0){
   e.setCancelled(true);if(!ready(p)||!p.getUniqueId().equals(h.owner))return;
   if(e.getClick()!=ClickType.LEFT)return;
   for(int i=0;i<CHESTS;i++)if(e.getRawSlot()==BUTTONS[i]){
    final int n=i+1;Bukkit.getScheduler().runTask(this,()->{if(p.isOnline()&&p.getOpenInventory().getTopInventory().getHolder()==h)chest(p,n);});break;
   }return;
  }
  if(!access(p,h)||open.get(h.owner)!=h||e instanceof InventoryCreativeEvent){e.setCancelled(true);return;}
  // Persist the completed inventory operation on the following server tick.
  Bukkit.getScheduler().runTask(this,()->{if(open.get(h.owner)==h&&!failed)save(h);});
 }
 @EventHandler(priority=EventPriority.HIGHEST)
 public void drag(InventoryDragEvent e){
  if(!(e.getView().getTopInventory().getHolder() instanceof Chest h))return;
  if(h.number==0||!(e.getWhoClicked() instanceof Player p)||!access(p,h)||open.get(h.owner)!=h){e.setCancelled(true);return;}
  Bukkit.getScheduler().runTask(this,()->{if(open.get(h.owner)==h&&!failed)save(h);});
 }
 @EventHandler public void close(InventoryCloseEvent e){
  if(e.getInventory().getHolder() instanceof Chest h&&h.number>0&&open.get(h.owner)==h){save(h);open.remove(h.owner,h);}
 }
 @EventHandler public void quit(PlayerQuitEvent e){Chest h=open.remove(e.getPlayer().getUniqueId());if(h!=null)save(h);}
 @Override public void onDisable(){
  for(Chest h:new ArrayList<>(open.values()))save(h);
  open.clear();
 }
 // Narrow owning-module bridge called by ValkyriaSeasons. No arbitrary paths or commands.
 public void validateSeasonReset(String target,String season)throws Exception{
  if(!Bukkit.isPrimaryThread()||!"ENDER_CHESTS".equals(target)||season==null||!season.matches("[A-Za-z0-9_-]{1,48}"))throw new IllegalArgumentException("Invalid reset target");
  if(failed||resetting||!Bukkit.getOnlinePlayers().isEmpty()||!open.isEmpty())throw new IllegalStateException("Enderchests must be healthy and empty of active sessions");
 }
 public void resetSeasonData(String target,String season)throws Exception{
  validateSeasonReset(target,season);
  if(season.equals(data.getString("last-reset-season")))return;
  resetting=true;
  try{data.set("players",null);data.set("last-reset-season",season);persist();}
  catch(Exception e){failed=true;throw e;}
  finally{resetting=false;}
 }
}
