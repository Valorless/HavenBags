In order to load custom languages into the HavenBags translator,
simply copy the files into this folder, (../HavenBags/custom_langs)
and HavenBags will automatically load and add them to its translation mapping.

These files are .json format, and should be structured as follows:

{
    "key": "value",
    "key2": "value2"
}

Where the key is the translation key, and the value is the translation value.

In the case your pack generator does not use the .json formatting in it's resource folder,
check the generated pack for the .json files, and copy those instead.

When done, in order to load these translations,
simply reload the plugin using /havenbags reload, 
and the translations will be loaded into the plugin.