package ru.ragnok123.bedWarsHelper;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.block.Block;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.item.Item;
import cn.nukkit.level.Level;
import cn.nukkit.plugin.PluginBase;
import cn.nukkit.utils.Config;
import cn.nukkit.blockentity.BlockEntity;
import cn.nukkit.blockentity.BlockEntitySign;

import java.util.*;
import java.util.Map.Entry;

public class Main extends PluginBase{
	
	public static Main instance;
	
	@SuppressWarnings("deprecation")
	@Override
	public void onEnable() {
		instance = this;

	}
	
	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
		Player p = (Player) sender;
		switch(cmd.getName()) {
		case "bwh":
			Level targetworld = getServer().getInstance().getLevelByName(args[0]);
			if(args[1].equals("create")) {
				/*for(BlockEntity be : targetworld.getBlockEntities().values()) {
					if(be instanceof BlockEntitySign) {
						BlockEntitySign sign = (BlockEntitySign)be;
						String action = sign.getText()[0];
						String parameter = sign.getText()[1];
						if(action.equalsIgnoreCase("build")) {
							int id = Integer.valueOf(parameter);
							targetworld.setBlock(sign, Block.get(id));
						} else if(action.equalsIgnoreCase("drop")) {
							String[] data = parameter.split(";");
							targetworld.dropItem(sign, Item.get(Integer.valueOf(data[0]), Integer.valueOf(data[1]), Integer.valueOf(data[2])));
							sign.close();
						} else if(action.equalsIgnoreCase("spawn")) {
							targetworld.setSpawnLocation(sign);
							p.sendMessage("New spawn set for sign location");
						}
					}
				}*/
				createNewArena(p, args[0]);
			} else if(args[1].equals("fix")) {
				for(BlockEntity be : p.getLevel().getBlockEntities().values()) {
					if(be instanceof BlockEntitySign) {
						BlockEntitySign sign = (BlockEntitySign)be;
						String LINE_ONE = sign.getText()[0];
						if(LINE_ONE == null) {
							p.getLevel().setBlock(sign, Block.get(0));
							sign.close();
						}
					}
				}
			}
		break;
		}
		return false;
	}
	
	public void createNewArena(Player p, String map) {
		Config cfg = new Config(this.getDataFolder() + "/" +map + ".yml", Config.YAML); 
		Level level = p.getLevel();
		HashMap<String,List<String>> spawners = new HashMap<String,List<String>>();
		List<String> generators = new ArrayList<String>();
		List<String> villagers = new ArrayList<String>();
		for(BlockEntity be : level.getBlockEntities().values()) {
			if(be instanceof BlockEntitySign) {
				BlockEntitySign sign = (BlockEntitySign)be;
				String LINE_ONE = sign.getText()[0];
				System.out.println(LINE_ONE + "......" + sign.getX() + "," + sign.getY() + ", " +sign.getZ());
				switch(LINE_ONE) {
				case "[SETTINGS]":
					String playermode = sign.getText()[1];
					String gamemode = sign.getText()[2];
					String maxPlayers = sign.getText()[3];
					
					cfg.set("type", playermode);
					cfg.set("regime", gamemode);
					cfg.set("maxPlayers", maxPlayers);
					break;
				case "[AUTHOR]":
					String author = sign.getText()[1];
					cfg.set("author", author);
					break;
				case "[MATERIALS]":
					String materials = sign.getText()[1];
					cfg.set("materials", materials);
					break;
				case "red":
				case "blue":
				case "green":
				case "yellow":
				case "black":
				case "white":
				case "gray":
				case "pink":
				case "purple":
				case "gold":
				case "lime":
				case "aqua":
					cfg.set("teams."+sign.getText()[0]+".spawnX",(int)sign.getX());
					cfg.set("teams."+sign.getText()[0]+".spawnY",(int)sign.getY());
					cfg.set("teams."+sign.getText()[0]+".spawnZ",(int)sign.getZ());
					break;
				case "bed":
					String team = sign.getText()[2];
					if(sign.getText()[1].equals("1")) {
						cfg.set("teams."+team+".bed1", String.valueOf((int)sign.getX()) + ";" + String.valueOf((int)sign.getY()-1) + ";" + String.valueOf((int)sign.getZ()));
					} else {
						cfg.set("teams."+team+".bed2", String.valueOf((int)sign.getX()) + ";" + String.valueOf((int)sign.getY()-1) + ";" + String.valueOf((int)sign.getZ()));
					}
					break;
				case "generators":
					String type = sign.getText()[1];
					String tier = sign.getText()[2];
					String coords = type+";"+String.valueOf((int)sign.getX()) + ";" + String.valueOf((int)sign.getY()-1) + ";" + String.valueOf((int)sign.getZ()) + ";" + tier;
					if(!sign.getText()[3].isEmpty()) {
						String teamm = sign.getText()[3];
						if(spawners.get(teamm) == null) {
							List<String> kek = new ArrayList<String>();
							kek.add(coords);
							spawners.put(teamm, kek);
						} else {
							spawners.get(teamm).add(coords);
						}
					} else {
						generators.add(coords);
					}
					break;
				case "villager":
					String vg = String.valueOf((int)sign.getX()) + ";" + String.valueOf((int)sign.getY()-1) + ";" + String.valueOf((int)sign.getZ());
					villagers.add(vg);
					break;
				}
			}
		}
		for(Entry<String, List<String>> teamGens : spawners.entrySet()) {
			cfg.set("teams."+teamGens.getKey()+".spawners", teamGens.getValue());
		}
		cfg.set("generators", generators);
		cfg.set("villagers", villagers);
		cfg.save();
	}
	
}
