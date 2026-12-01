//sftpMain.java



final static String cbsSourceFolder      = "/REKYC/UTIL_5_ZIP_CREATION/CBS_DATA";
final static String manifestSourceFolder = "/REKYC/UTIL_5_ZIP_CREATION/MANIFEST_FILE";





		}   // end of for(String lcpc : lcpcList)

		// NEW: send CBS dump and manifest files (manifest last)
		sendExtraFiles(cbsSourceFolder, lcpcList, "CBS_DATA");
		sendExtraFiles(manifestSourceFolder, lcpcList, "MANIFEST_FILE");

		log.info("Response file sent .................");






//Add this method inside the class (next to Filedelete):

	private static void sendExtraFiles(String srcFolder, String[] lcpcList, String bkpSubFolder) {
		log.info("Checking extra files in : " + srcFolder);

		File[] files = new File(srcFolder).listFiles(File::isFile);
		if (files == null || files.length == 0) {
			log.error("No files found in " + srcFolder);
			return;
		}

		File bkpDir = new File(bkpRootFolder + "/" + bkpSubFolder);
		if (!bkpDir.exists()) {
			bkpDir.mkdirs();
		}

		for (File f : files) {
			boolean sentToAll = lcpcList.length > 0;

			for (String lcpc : lcpcList) {
				boolean ok = Utils.REP_SFTPfile(f.getName(), srcFolder, lcpc);
				log.info("Transfer " + f.getName() + " for LCPC " + lcpc + " :: " + ok);
				if (!ok) {
					sentToAll = false;
				}
			}

			// back up and delete only if it reached every LCPC destination
			if (sentToAll) {
				try {
					File bkpFile = new File(bkpDir, f.getName());
					Files.copy(f.toPath(), bkpFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
					log.info("Push to bkp : " + bkpFile.getAbsolutePath());
					log.info("result of delete file :: " + Filedelete(f));
				} catch (Exception e) {
					log.error("Backup/delete failed for " + f.getName() + " : " + e.getMessage());
				}
			} else {
				log.error("File not sent to all destinations, kept in source : " + f.getName());
			}
		}
}
