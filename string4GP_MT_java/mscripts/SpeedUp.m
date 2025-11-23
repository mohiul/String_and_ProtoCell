clear;
fileLoc = 'C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_2021_11_02\';

trans_mt_1 = dlmread(strcat([fileLoc, '1\slurm']), '\t');
trans_mt_8 = dlmread(strcat([fileLoc, '8\slurm']), '\t');
trans_mt_16 = dlmread(strcat([fileLoc, '16\slurm']), '\t');
trans_mt_32 = dlmread(strcat([fileLoc, '32\slurm']), '\t');
trans_mt_64 = dlmread(strcat([fileLoc, '64\slurm']), '\t');
%trans_mt_96 = dlmread(strcat([fileLoc, '96\slurm']), '\t');

m_trans_mt_1 = mean(trans_mt_1./trans_mt_1);
std_trans_mt_1 = std(trans_mt_1./trans_mt_1);
m_trans_mt_8 = mean(trans_mt_1./trans_mt_8);
std_trans_mt_8 = std(trans_mt_1./trans_mt_8);
m_trans_mt_16 = mean(trans_mt_1./trans_mt_16);
std_trans_mt_16 = std(trans_mt_1./trans_mt_16);
m_trans_mt_32 = mean(trans_mt_1./trans_mt_32);
std_trans_mt_32 = std(trans_mt_1./trans_mt_32);
m_trans_mt_64 = mean(trans_mt_1./trans_mt_64);
std_trans_mt_64 = std(trans_mt_1./trans_mt_64);
%m_trans_mt_96 = mean(trans_mt_1./trans_mt_96);
%std_trans_mt_96 = std(trans_mt_1./trans_mt_96);

meanArr = [[1, 8, 16, 32, 64]; [m_trans_mt_1, m_trans_mt_8, m_trans_mt_16, m_trans_mt_32, m_trans_mt_64]];
stdArray = [std_trans_mt_1, std_trans_mt_8, std_trans_mt_16, std_trans_mt_32, std_trans_mt_64];
errorbar(meanArr(1,:), meanArr(2,:), stdArray); hold on;
scatter(meanArr(1,:), meanArr(2,:));

title('Speedup using multiple of threads');
xlabel('Number of Threads');
ylabel('Speedup of Execution Time');
ylim([0.5 5.5]);
xlim([-5 70]);
