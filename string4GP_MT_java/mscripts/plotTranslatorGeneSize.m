clear;
fileLoc = 'C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_21_09_26\';

trans_gs_100 = dlmread(strcat([fileLoc, '100\translator']), '\t');
trans_gs_300 = dlmread(strcat([fileLoc, '300\translator']), '\t');
trans_gs_500 = dlmread(strcat(['C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_21_09_16\cedar\results_21_09_16\txt\', 'translator']), '\t');
trans_gs_700 = dlmread(strcat([fileLoc, '700\translator']), '\t');
trans_gs_900 = dlmread(strcat([fileLoc, '900\translator']), '\t');

max_indx = 5000;
trans_gs_500 = trans_gs_500(:, 1:max_indx);

trans_gs_100 = 1 - trans_gs_100./trans_gs_100(:,1);
trans_gs_300 = 1 - trans_gs_300./trans_gs_300(:,1);
trans_gs_500 = 1 - trans_gs_500./trans_gs_500(:,1);
trans_gs_700 = 1 - trans_gs_700./trans_gs_700(:,1);
trans_gs_900 = 1 - trans_gs_900./trans_gs_900(:,1);


m_trans_gs_100 = mean(trans_gs_100,1);
m_trans_gs_300 = mean(trans_gs_300,1);
m_trans_gs_500 = mean(trans_gs_500,1);
m_trans_gs_700 = mean(trans_gs_700,1);
m_trans_gs_900 = mean(trans_gs_900,1);

indices = 1:max_indx;
plot(indices, m_trans_gs_100,'-', ...
    indices, m_trans_gs_300, '.', ...
    indices, m_trans_gs_500, '--', ...
    indices, m_trans_gs_700, '.-', ...
    indices, m_trans_gs_900, '-.');
title('Evolution of a Translator: Gene Size Variation');
xlabel('Number of Generations');
ylabel('Average of 30 executions');
legend('Gene Size: 100', 'Gene Size: 300', 'Gene Size: 500', 'Gene Size: 700', 'Gene Size: 900');
