

//1. Properties file (SftpPush.properties), add:

manifest.dest.folder=<your manifest destination path>

//The key must exist, because getProperty() throws if it is missing.

//2. Utils (REP_SFTPfile file)

//Add this next to the other static fields:

	static String MANIFEST_DEST = DMSProperties.getInstance().getProperty("manifest.dest.folder");

//Replace your current REP_SFTPfile method header and first lines with the following. The rest of the body stays exactly as it is.

	public static boolean REP_SFTPfile(String zip, String inputPath, String lcpcCode) {
	    String sftpDest = SFTPDIR + "/" + lcpcCode + "/" + OutputFold;
	    return sftpUpload(zip, inputPath, sftpDest);
	}

	// NEW: manifest goes to its own destination
	public static boolean REP_SFTPManifest(String file, String inputPath) {
	    return sftpUpload(file, inputPath, MANIFEST_DEST);
	}

	private static boolean sftpUpload(String zip, String inputPath, String sftpDest) {
	    Session session = null;
	    Channel channel = null;
	    ChannelSftp sftpchannel = null;
	    JSch jSch = new JSch();

	    try {
	        log.info("inside sftp method : ");
	        // (the old "String sftpDest = ..." line is removed from here)
	        log.info("SFTP_DIR : " + sftpDest);

	        // ... rest of the body unchanged (session, channel, lcd, put, catch, finally) ...

//3. sftpMain

//Change the two calls after the LCPC loop to:

		sendExtraFiles(cbsSourceFolder, lcpcList, "CBS_DATA");          // existing destination, per LCPC
		sendManifestFiles(manifestSourceFolder, "MANIFEST_FILE");        // NEW: manifest destination, once

//Then add this new method next to sendExtraFiles:

	private static void sendManifestFiles(String srcFolder, String bkpSubFolder) {
		log.info("Checking manifest files in : " + srcFolder);

		File[] files = new File(srcFolder).listFiles(File::isFile);
		if (files == null || files.length == 0) {
			log.error("No manifest files found in " + srcFolder);
			return;
		}

		File bkpDir = new File(bkpRootFolder + "/" + bkpSubFolder);
		if (!bkpDir.exists()) {
			bkpDir.mkdirs();
		}

		for (File f : files) {
			boolean ok = Utils.REP_SFTPManifest(f.getName(), srcFolder);
			log.info("Manifest transfer " + f.getName() + " :: " + ok);

			if (ok) {
				try {
					File bkpFile = new File(bkpDir, f.getName());
					Files.copy(f.toPath(), bkpFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
					log.info("Push to bkp : " + bkpFile.getAbsolutePath());
					log.info("result of delete file :: " + Filedelete(f));
				} catch (Exception e) {
					log.error("Backup/delete failed for " + f.getName() + " : " + e.getMessage());
				}
			} else {
				log.error("Manifest not sent, kept in source : " + f.getName());
			}
		}
	}
