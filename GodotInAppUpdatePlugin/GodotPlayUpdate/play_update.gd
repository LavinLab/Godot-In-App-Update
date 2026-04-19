extends Node

signal update_available
signal no_update_available
signal update_error(message)
signal update_completed

var _plugin = null

func _ready() -> void:
	if Engine.has_singleton("GodotPlayUpdate"):
		_plugin = Engine.get_singleton("GodotPlayUpdate")
		_plugin.connect("update_available", func(): update_available.emit())
		_plugin.connect("no_update_available", func(): no_update_available.emit())
		_plugin.connect("update_error", func(msg): update_error.emit(msg))
		_plugin.connect("update_completed", func(): update_completed.emit())
		_plugin.initPlugin()
		print("[PlayUpdate] Ready")
	else:
		printerr("[PlayUpdate] Plugin not found")

func set_mode(mode: String) -> void:
	if _plugin:
		_plugin.setUpdateMode(mode)

func check() -> void:
	if _plugin:
		_plugin.checkForUpdates()
