package com.example;

import com.google.inject.Provides;
import javax.inject.Inject;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.MenuAction;
import net.runelite.api.NPC;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@Slf4j
@PluginDescriptor(
	name = "Runomicon"
)
public class ExamplePlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ExampleConfig config;

	@Override
	protected void startUp() throws Exception
	{
		log.debug("Example started!");
	}

	@Override
	protected void shutDown() throws Exception
	{
		log.debug("Example stopped!");
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		if (gameStateChanged.getGameState() == GameState.LOGGED_IN)
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", "Example says " + config.greeting(), null);
		}
	}

	// Event that fires each time a line, such as "Talk-to" or "Examine", is added to the right-click menu. @Subscribe makes it so Runelite calls this method automatically.
	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		NPC npc = event.getMenuEntry().getNpc();
		if (event.getMenuEntry().getType() == MenuAction.EXAMINE_NPC && npc != null)
		{
			client.getMenu().createMenuEntry(1)
				.setOption("Inspect")
				.setTarget(event.getTarget())
				.setType(MenuAction.RUNELITE)
				.onClick(e -> showInspectWindow(npc));
		}
	}

	// Function for the inspect window
	private void showInspectWindow(NPC npc)
	{
		// Game information for the inspect window
		// Retrieve basic NPC information for the inspect window
		String name = npc.getName();
		int combatLevel = npc.getCombatLevel();
		int id = npc.getId();

		// Wiki Information for the inspect window

		// The window itself
		SwingUtilities.invokeLater(() -> 
		{
			JLabel label = new JLabel("<html><h1>" + name + "</h1>" 
				+ "<p>Combat Level: " + combatLevel + "<br>"
				+ "NPC ID: " + id + "<br><br>"
				+ "Wiki info coming soon...</html>");
			label.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

			JDialog dialog = new JDialog();
			dialog.setTitle("Inspect");
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setAlwaysOnTop(true);
			dialog.add(label);
			dialog.pack();
			dialog.setLocationRelativeTo(null);
			dialog.setVisible(true);
		});

	}

	@Provides
	ExampleConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ExampleConfig.class);
	}
}
