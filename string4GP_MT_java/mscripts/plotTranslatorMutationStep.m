clear;
fileLoc = 'C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_ms_21_09_29\txt\';

trans_ms_2 = dlmread(strcat([fileLoc, '2\translator']), '\t');
trans_ms_5 = dlmread(strcat([fileLoc, '5\translator']), '\t');
trans_ms_10 = dlmread(strcat([fileLoc, '10\translator']), '\t');
trans_ms_20 = dlmread(strcat(['C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_21_09_16\cedar\results_21_09_16\txt\', 'translator']), '\t');
trans_ms_30 = dlmread(strcat([fileLoc, '30\translator']), '\t');
trans_ms_50 = dlmread(strcat([fileLoc, '50\translator']), '\t');
trans_ms_100 = dlmread(strcat([fileLoc, '100\translator']), '\t');

max_indx = 5000;
trans_ms_20 = trans_ms_20(:, 1:max_indx);

trans_ms_2 = 1 - trans_ms_2./trans_ms_2(:,1);
trans_ms_5 = 1 - trans_ms_5./trans_ms_5(:,1);
trans_ms_10 = 1 - trans_ms_10./trans_ms_10(:,1);
trans_ms_20 = 1 - trans_ms_20./trans_ms_20(:,1);
trans_ms_30 = 1 - trans_ms_30./trans_ms_30(:,1);
trans_ms_50 = 1 - trans_ms_50./trans_ms_50(:,1);
trans_ms_100 = 1 - trans_ms_100./trans_ms_100(:,1);


m_trans_ms_2 = mean(trans_ms_2,1);
m_trans_ms_5 = mean(trans_ms_5,1);
m_trans_ms_10 = mean(trans_ms_10,1);
m_trans_ms_20 = mean(trans_ms_20,1);
m_trans_ms_30 = mean(trans_ms_30,1);
m_trans_ms_50 = mean(trans_ms_50,1);
m_trans_ms_100 = mean(trans_ms_100,1);

indices = 1:max_indx;
plot(indices, m_trans_ms_2,'-', ...
    indices, m_trans_ms_5, '.', ...
    indices, m_trans_ms_10, '--', ...
    indices, m_trans_ms_20, '.-', ...
    indices, m_trans_ms_30, '-.', ...
    indices, m_trans_ms_50, '-.', ...
    indices, m_trans_ms_100, '-.');
title('Evolution of a Translator: Mutation Step Size Variation');
xlabel('Number of Generations');
ylabel('Average of 30 executions');
legend('Steps: 2', ...
    'Steps: 5', ...
    'Steps: 10', ...
    'Steps: 20', ...
    'Steps: 30', ...
    'Steps: 50', ...
    'Steps: 100');
