package tarutils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Main {
	public static void main(String[] args) throws Exception {
		new Main().start(args);
	}
	
	private void start(String[] args) throws Exception {
		String filePrefix = args[0];
		long fileSize = Long.parseLong(args[1]);
		List<String> filesToDump = loadFilesToDump(args[2]);
		Map<String, IndexInfo> index = loadIndex(args[3]);
		String destDir = args[4];
		byte[] buffer = new byte[1024*1024];
		
		boolean dumpToStdOut = (destDir.equals("-"))?true:false;
		
		if (!dumpToStdOut && !new File(destDir).exists()) {
			System.err.println("Output directory does not exist: " + destDir);
			System.exit(1);
		}
		
		List<Plan> plan = makePlan(filePrefix, fileSize, filesToDump, index); 
		
		Set<String> inputs = new HashSet<>();
		for (Plan step : plan) {
			inputs.add(step.getInputFileName());
		}
		boolean proceed = true;
		List<String> sortedInputs = new ArrayList<>(inputs);
		sortedInputs.sort(new Comparator<String>() {
			@Override
			public int compare(String o1, String o2) {
				return o1.compareTo(o2);
			}});
		for (String input : sortedInputs) {
			if (!new File(input).exists()) {
				System.err.println("missing input file: " + input);
				proceed = false;
			}
		}

		if (proceed) {
			OutputStream out = null;
			String lastOutputFile = null;
			for (Plan step : plan) {
				if (!dumpToStdOut) {
					if (out != null && lastOutputFile != null && !lastOutputFile.equals(step.getOutputFileName())) {
						out.flush();
						out.close();
						out = null;
					}
					if (out == null) {
						lastOutputFile = step.getOutputFileName();
						out = new FileOutputStream(destDir + File.separatorChar + step.getOutputFileName());
					}
				}
				try (RandomAccessFile file = new RandomAccessFile(step.getInputFileName(),"r")) {
					file.seek(step.getOffset());
					long amountToRead = step.getSize();
					while (amountToRead > 0) {
						int amountRead = file.read(buffer, 0, (int)Long.min(amountToRead, buffer.length));
						if (amountRead == -1)
							throw new RuntimeException("EOF Reached");
						amountToRead -= amountRead;
						if (dumpToStdOut)
							System.out.write(buffer, 0, amountRead);
						else
							out.write(buffer, 0, amountRead);
					}
				}
			}
			if (out != null) {
				out.flush();
				out.close();
			}
		} else
			System.exit(1);
	}

	private List<Plan> makePlan(String filePrefix, long fileSize, List<String> filesToDump,
			Map<String, IndexInfo> index) {
		List<Plan> plan = new ArrayList<>();
		for (String fileToDump : filesToDump) {
			IndexInfo info = index.get(fileToDump);
			if (info == null)
				throw new RuntimeException("No index for: " + fileToDump);
			
			int fileNum = (int)(info.getOffset() / fileSize);
			
			String containedInFile = filePrefix + String.format("%5d", fileNum).replace(' ', '0');
			
			long offsetIntoFile = info.getOffset() % fileSize;

			long size = info.getSize();
			while (offsetIntoFile + size > fileSize) {
				long currentSize = fileSize - offsetIntoFile;
				plan.add(new Plan(containedInFile, fileToDump, offsetIntoFile, currentSize));
				size -= currentSize;
				fileNum++;
				containedInFile = filePrefix + String.format("%5d", fileNum).replace(' ', '0');
				offsetIntoFile = 0;
			}
			plan.add(new Plan(containedInFile, fileToDump, offsetIntoFile, size));

		}
		return plan;
	}

	private Map<String, IndexInfo> loadIndex(String indexFile) throws Exception {
		Map<String, IndexInfo> map = new HashMap<>();

		try (BufferedReader in = new BufferedReader(new FileReader(indexFile))) {
			String s;
			while ((s = in.readLine()) != null) {
					s = s.trim();
					int lastSpace = s.lastIndexOf(' ');
					int nextToLastSpace = s.lastIndexOf(' ', lastSpace-1);
					String fileName = s.substring(0, nextToLastSpace).trim();
					long offset = Long.parseLong(s.substring(nextToLastSpace+1,lastSpace));
					long size = Long.parseLong(s.substring(lastSpace+1));
					map.put(fileName, new IndexInfo(offset,size));
			}
		}
		
		return map;
	}

	private List<String> loadFilesToDump(String filesToDump) throws Exception {
		List list = new ArrayList<>();

		try (BufferedReader in = new BufferedReader(new FileReader(filesToDump))) {
			String s;
			while ((s = in.readLine()) != null) {
				list.add(s);
			}
		}
		
		return list;
	}
}
